package com.dongfang.gongkao.service;

import com.dongfang.gongkao.dto.AnswerRequest;
import com.dongfang.gongkao.dto.AnswerResult;
import com.dongfang.gongkao.entity.PracticeRecord;
import com.dongfang.gongkao.entity.Question;
import com.dongfang.gongkao.mapper.PracticeRecordMapper;
import com.dongfang.gongkao.mapper.QuestionMapper;
import com.dongfang.gongkao.security.AuthUser;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 刷题业务：判题落库、错题本、个人正确率统计
 */
@Service
public class PracticeService {

    private final QuestionMapper questionMapper;
    private final PracticeRecordMapper recordMapper;

    public PracticeService(QuestionMapper questionMapper, PracticeRecordMapper recordMapper) {
        this.questionMapper = questionMapper;
        this.recordMapper = recordMapper;
    }

    public AnswerResult answer(AuthUser user, AnswerRequest req) {
        Question question = questionMapper.findById(req.getQuestionId());
        if (question == null) {
            throw new com.dongfang.gongkao.common.BusinessException("题目不存在");
        }
        String chosen = req.getChosen().trim().toUpperCase();
        boolean correct = question.getAnswer().equalsIgnoreCase(chosen);
        PracticeRecord record = new PracticeRecord();
        record.setUserId(user.id());
        record.setQuestionId(question.getId());
        record.setChosen(chosen);
        record.setCorrect(correct ? 1 : 0);
        record.setCostMs(req.getCostMs() == null ? 0 : Math.max(0, req.getCostMs()));
        recordMapper.insert(record);
        return new AnswerResult(correct, question.getAnswer(), question.getAnalysis());
    }

    public Map<String, Object> myStats(AuthUser user) {
        long total = recordMapper.countByUser(user.id());
        long correct = recordMapper.countCorrectByUser(user.id());
        long today = recordMapper.countToday(user.id());
        long todayCorrect = recordMapper.countTodayCorrect(user.id());
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("correct", correct);
        data.put("wrong", total - correct);
        data.put("accuracy", total == 0 ? 0 : Math.round(correct * 1000.0 / total) / 10.0);
        data.put("today", today);
        data.put("todayCorrect", todayCorrect);
        data.put("todayAccuracy", today == 0 ? 0 : Math.round(todayCorrect * 1000.0 / today) / 10.0);
        data.put("byCategory", recordMapper.statsByCategory(user.id()));
        data.put("trend7Days", recordMapper.trend7Days(user.id()));
        data.put("wrongBookCount", recordMapper.countWrongBook(user.id()));
        return data;
    }

    /** 五大模块卡片：题库题量 + 我的已答数与正确率，并带小板块明细 */
    public List<Map<String, Object>> modules(AuthUser user) {
        List<Map<String, Object>> all = questionMapper.countByCategory();
        Map<String, Map<String, Object>> mine = new HashMap<>();
        for (Map<String, Object> row : recordMapper.statsByCategory(user.id())) {
            mine.put(String.valueOf(row.get("name")), row);
        }

        // 小板块题量与小板块答题量，按「模块 + 小板块」归集
        Map<String, Long> subTotal = new HashMap<>();
        Map<String, Long> subAnswered = new HashMap<>();
        Map<String, Long> subCorrect = new HashMap<>();
        List<String> subOrder = new java.util.ArrayList<>();
        for (Map<String, Object> row : questionMapper.countBySubCategory()) {
            String cat = String.valueOf(row.get("cat"));
            String sub = String.valueOf(row.get("sub"));
            String key = cat + "||" + sub;
            if (!subOrder.contains(key)) {
                subOrder.add(key);
            }
            subTotal.put(key, ((Number) row.get("total")).longValue());
        }
        for (Map<String, Object> row : recordMapper.statsBySubCategory(user.id())) {
            String key = row.get("cat") + "||" + row.get("sub");
            subAnswered.put(key, ((Number) row.get("total")).longValue());
            subCorrect.put(key, row.get("correct") == null ? 0L : ((Number) row.get("correct")).longValue());
        }

        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Map<String, Object> row : all) {
            String category = String.valueOf(row.get("name"));
            long total = ((Number) row.get("value")).longValue();
            Map<String, Object> stat = mine.get(category);
            long answered = stat == null ? 0 : ((Number) stat.get("total")).longValue();
            long correct = stat == null || stat.get("correct") == null ? 0 : ((Number) stat.get("correct")).longValue();

            List<Map<String, Object>> children = new java.util.ArrayList<>();
            for (String key : subOrder) {
                if (!key.startsWith(category + "||")) {
                    continue;
                }
                String sub = key.substring(category.length() + 2);
                long subAll = subTotal.getOrDefault(key, 0L);
                long subDone = subAnswered.getOrDefault(key, 0L);
                long subOk = subCorrect.getOrDefault(key, 0L);
                Map<String, Object> child = new HashMap<>();
                child.put("sub", sub);
                child.put("total", subAll);
                child.put("answered", subDone);
                child.put("accuracy", subDone == 0 ? null : Math.round(subOk * 1000.0 / subDone) / 10.0);
                children.add(child);
            }

            Map<String, Object> item = new HashMap<>();
            item.put("category", category);
            item.put("total", total);
            item.put("answered", answered);
            item.put("accuracy", answered == 0 ? null : Math.round(correct * 1000.0 / answered) / 10.0);
            item.put("children", children);
            result.add(item);
        }
        return result;
    }

    public Map<String, Object> wrongBook(AuthUser user, int pageNum, int pageSize) {
        int offset = Math.max(0, (pageNum - 1) * pageSize);
        List<com.dongfang.gongkao.entity.Question> list = recordMapper.pageWrongBook(user.id(), offset, pageSize);
        Map<String, Object> data = new HashMap<>();
        data.put("total", recordMapper.countWrongBook(user.id()));
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        data.put("list", list);
        return data;
    }

    public Map<String, Object> globalStats() {
        long total = recordMapper.countAll();
        long correct = recordMapper.countAllCorrect();
        Map<String, Object> data = new HashMap<>();
        data.put("totalAnswer", total);
        data.put("accuracy", total == 0 ? 0 : Math.round(correct * 1000.0 / total) / 10.0);
        data.put("activeUsers", recordMapper.countActiveUsers());
        return data;
    }
}
