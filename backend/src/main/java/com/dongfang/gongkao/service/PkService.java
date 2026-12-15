package com.dongfang.gongkao.service;

import com.dongfang.gongkao.common.BusinessException;
import com.dongfang.gongkao.entity.PkPlayer;
import com.dongfang.gongkao.entity.PkRoom;
import com.dongfang.gongkao.entity.Question;
import com.dongfang.gongkao.mapper.PkMapper;
import com.dongfang.gongkao.mapper.QuestionMapper;
import com.dongfang.gongkao.security.AuthUser;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 多人 PK：3~5 人同房对战，同一组 10 道题，各自独立作答，按答对题数排名。
 */
@Service
public class PkService {

    private static final int PK_SIZE = 10;
    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 5;

    private final PkMapper pkMapper;
    private final QuestionMapper questionMapper;

    public PkService(PkMapper pkMapper, QuestionMapper questionMapper) {
        this.pkMapper = pkMapper;
        this.questionMapper = questionMapper;
    }

    public Map<String, Object> create(AuthUser user, Integer maxPlayers) {
        int cap = maxPlayers == null ? MAX_PLAYERS : Math.max(MIN_PLAYERS, Math.min(MAX_PLAYERS, maxPlayers));
        List<Question> picked = questionMapper.randomPick(null, null, null, PK_SIZE);
        if (picked.size() < PK_SIZE) {
            throw new BusinessException("题库题目不足，无法发起对战");
        }
        PkRoom room = new PkRoom();
        room.setCode(newCode());
        room.setOwnerId(user.id());
        room.setQuestionIds(picked.stream().map(q -> String.valueOf(q.getId())).collect(Collectors.joining(",")));
        room.setMaxPlayers(cap);
        pkMapper.insertRoom(room);
        pkMapper.addPlayer(room.getId(), user.id(), user.nickname());
        pkMapper.purgeOldPlayers();
        pkMapper.purgeOldRooms();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("code", room.getCode());
        data.put("maxPlayers", cap);
        return data;
    }

    public Map<String, Object> join(AuthUser user, String code) {
        PkRoom room = require(code);
        if ("FINISHED".equals(room.getStatus())) {
            throw new BusinessException("该房间已结束，请重新创建");
        }
        PkPlayer mine = pkMapper.findPlayer(room.getId(), user.id());
        if (mine != null) {
            return state(user, code);
        }
        if ("PLAYING".equals(room.getStatus())) {
            throw new BusinessException("对战已经开始，无法中途加入");
        }
        if (pkMapper.countPlayers(room.getId()) >= room.getMaxPlayers()) {
            throw new BusinessException("房间已满 " + room.getMaxPlayers() + " 人");
        }
        pkMapper.addPlayer(room.getId(), user.id(), user.nickname());
        return state(user, code);
    }

    public Map<String, Object> start(AuthUser user, String code) {
        PkRoom room = require(code);
        if (!room.getOwnerId().equals(user.id())) {
            throw new BusinessException("只有房主可以开始对战");
        }
        int count = pkMapper.countPlayers(room.getId());
        if (count < MIN_PLAYERS) {
            throw new BusinessException("至少 2 人才能开始");
        }
        pkMapper.updateRoomStatus(room.getId(), "PLAYING");
        return state(user, code);
    }

    public Map<String, Object> state(AuthUser user, String code) {
        PkRoom room = require(code);
        PkPlayer mine = pkMapper.findPlayer(room.getId(), user.id());
        if (mine == null) {
            throw new BusinessException("你不在这个房间里");
        }
        List<Long> ids = ids(room);
        List<PkPlayer> players = pkMapper.players(room.getId());
        int myIdx = nz(mine.getQIdx());
        int myScore = nz(mine.getScore());

        List<Map<String, Object>> board = new ArrayList<>();
        int rank = 1;
        for (PkPlayer p : players) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", p.getName());
            row.put("score", nz(p.getScore()));
            row.put("idx", nz(p.getQIdx()));
            row.put("finished", nz(p.getFinished()) == 1 || nz(p.getQIdx()) >= ids.size());
            row.put("me", p.getUserId().equals(user.id()));
            row.put("rank", rank++);
            board.add(row);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("code", room.getCode());
        data.put("status", room.getStatus());
        data.put("owner", room.getOwnerId().equals(user.id()));
        data.put("maxPlayers", room.getMaxPlayers());
        data.put("playerCount", players.size());
        data.put("total", ids.size());
        data.put("myName", mine.getName());
        data.put("myScore", myScore);
        data.put("myIdx", myIdx);
        data.put("myFinished", myIdx >= ids.size());
        data.put("players", board);
        data.put("question", myIdx < ids.size() ? safeQuestion(questionMapper.findById(ids.get(myIdx))) : null);
        return data;
    }

    public Map<String, Object> answer(AuthUser user, String code, int index, String chosen) {
        PkRoom room = require(code);
        if (!"PLAYING".equals(room.getStatus())) {
            throw new BusinessException("对战尚未开始");
        }
        PkPlayer mine = pkMapper.findPlayer(room.getId(), user.id());
        if (mine == null) {
            throw new BusinessException("你不在这个房间里");
        }
        List<Long> ids = ids(room);
        if (index != nz(mine.getQIdx())) {
            throw new BusinessException("题号不匹配，请刷新后重试");
        }
        Question q = questionMapper.findById(ids.get(index));
        if (q == null) {
            throw new BusinessException("题目不存在");
        }
        boolean correct = q.getAnswer() != null && q.getAnswer().equalsIgnoreCase(chosen == null ? "" : chosen.trim());
        int score = nz(mine.getScore()) + (correct ? 1 : 0);
        int next = index + 1;
        int finished = next >= ids.size() ? 1 : 0;
        pkMapper.updatePlayer(mine.getId(), score, next, finished);

        List<PkPlayer> players = pkMapper.players(room.getId());
        boolean allDone = players.size() >= MIN_PLAYERS
                && players.stream().allMatch(p -> nz(p.getQIdx()) >= ids.size());
        if (allDone) {
            pkMapper.updateRoomStatus(room.getId(), "FINISHED");
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("correct", correct);
        data.put("answer", q.getAnswer());
        data.put("analysis", q.getAnalysis());
        data.put("myScore", score);
        data.put("nextIdx", next);
        data.put("allDone", allDone);
        return data;
    }

    private PkRoom require(String code) {
        PkRoom room = pkMapper.findRoom(code);
        if (room == null) {
            throw new BusinessException("房间不存在，请核对房间号");
        }
        return room;
    }

    private List<Long> ids(PkRoom room) {
        List<Long> list = new ArrayList<>();
        if (room.getQuestionIds() == null || room.getQuestionIds().isBlank()) {
            return list;
        }
        for (String s : room.getQuestionIds().split(",")) {
            if (!s.isBlank()) {
                list.add(Long.parseLong(s.trim()));
            }
        }
        return list;
    }

    /** 下发给前端时隐去正确答案与解析 */
    private Map<String, Object> safeQuestion(Question q) {
        if (q == null) {
            return null;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", q.getId());
        m.put("category", q.getCategory());
        m.put("difficulty", q.getDifficulty());
        m.put("stem", q.getStem());
        m.put("optionA", q.getOptionA());
        m.put("optionB", q.getOptionB());
        m.put("optionC", q.getOptionC());
        m.put("optionD", q.getOptionD());
        m.put("image", q.getImage());
        return m;
    }

    private int nz(Integer v) {
        return v == null ? 0 : v;
    }

    private String newCode() {
        for (int i = 0; i < 20; i++) {
            String code = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
            if (pkMapper.findRoom(code) == null) {
                return code;
            }
        }
        throw new BusinessException("房间号生成失败，请重试");
    }
}


