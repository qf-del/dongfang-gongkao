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
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("correct", correct);
        data.put("wrong", total - correct);
        data.put("accuracy", total == 0 ? 0 : Math.round(correct * 1000.0 / total) / 10.0);
        data.put("byCategory", recordMapper.statsByCategory(user.id()));
        data.put("trend7Days", recordMapper.trend7Days(user.id()));
        data.put("wrongBookCount", recordMapper.countWrongBook(user.id()));
        return data;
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
