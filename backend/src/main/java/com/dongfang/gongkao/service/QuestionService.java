package com.dongfang.gongkao.service;

import com.dongfang.gongkao.common.BusinessException;
import com.dongfang.gongkao.common.PageResult;
import com.dongfang.gongkao.entity.Question;
import com.dongfang.gongkao.mapper.QuestionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 题库业务：分页检索、随机组卷、后台维护
 */
@Service
public class QuestionService {

    private final QuestionMapper questionMapper;

    public QuestionService(QuestionMapper questionMapper) {
        this.questionMapper = questionMapper;
    }

    public PageResult<Question> page(String keyword, String category, Integer difficulty,
                                     Integer status, int pageNum, int pageSize) {
        int offset = Math.max(0, (pageNum - 1) * pageSize);
        long total = questionMapper.countPage(keyword, category, difficulty, status);
        return new PageResult<>(total, pageNum, pageSize,
                questionMapper.page(keyword, category, difficulty, status, offset, pageSize));
    }

    public List<Question> randomPick(String category, String sub, Integer difficulty, int limit) {
        int size = Math.min(Math.max(limit, 1), 50);
        List<Question> list = questionMapper.randomPick(category, sub, difficulty, size);
        if (list.isEmpty()) {
            throw new BusinessException("该条件下暂时没有题目，换个模块试试");
        }
        return list;
    }

    public Question findById(Long id) {
        Question q = questionMapper.findById(id);
        if (q == null) {
            throw new BusinessException("题目不存在");
        }
        return q;
    }

    public void create(Question question) {
        validate(question);
        questionMapper.insert(question);
    }

    public void update(Question question) {
        if (question.getId() == null) {
            throw new BusinessException("题目 ID 不能为空");
        }
        validate(question);
        if (question.getStatus() == null) {
            question.setStatus(1);
        }
        questionMapper.update(question);
    }

    public void delete(Long id) {
        questionMapper.deleteById(id);
    }

    private void validate(Question q) {
        if (q.getAnswer() == null || !q.getAnswer().matches("[A-Da-d]")) {
            throw new BusinessException("答案必须是 A/B/C/D");
        }
        q.setAnswer(q.getAnswer().toUpperCase());
        if (q.getDifficulty() == null || q.getDifficulty() < 1 || q.getDifficulty() > 3) {
            q.setDifficulty(1);
        }
    }
}

