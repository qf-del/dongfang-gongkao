package com.dongfang.gongkao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dongfang.gongkao.entity.Question;
import com.dongfang.gongkao.mapper.QuestionMapper;
import com.dongfang.gongkao.service.QuestionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionMapper questionMapper;
    private final ObjectMapper objectMapper;

    @Override
    public List<Question> list(String module) {
        List<Question> list = questionMapper.selectByModule(module == null ? "all" : module);
        // 给前端拼成 options 数组
        for (Question q : list) {
            q.setOptions(new String[]{
                    q.getOptA() == null ? "" : q.getOptA(),
                    q.getOptB() == null ? "" : q.getOptB(),
                    q.getOptC() == null ? "" : q.getOptC(),
                    q.getOptD() == null ? "" : q.getOptD()
            });
        }
        return list;
    }

    @Override
    public Question getById(Long id) {
        return questionMapper.selectById(id);
    }

    /**
     * 从原 Node 版 questions.json 批量导入到 MySQL
     * 用法：POST /api/admin/questions/import?file=xxx.json
     *  或  CommandLineRunner 在启动时自动迁移
     */
    @Override
    @Transactional
    public int importFromJsonFile(String jsonFilePath) {
        try {
            JsonNode root = objectMapper.readTree(new File(jsonFilePath));
            List<Question> toInsert = new ArrayList<>();
            for (JsonNode n : root) {
                Question q = new Question();
                q.setQCode(pathStr(n, "id"));
                q.setModule(pathStr(n, "module"));
                q.setPoint(pathStr(n, "point"));
                q.setStem(pathStr(n, "stem"));
                q.setAnalysis(pathStr(n, "analysis"));
                q.setImage(pathStr(n, "image"));
                q.setAnswer(n.has("answer") && !n.get("answer").isNull() ? n.get("answer").asInt() : null);

                JsonNode opts = n.get("options");
                if (opts != null && opts.isArray() && opts.size() >= 4) {
                    q.setOptA(pathStr(opts, 0));
                    q.setOptB(pathStr(opts, 1));
                    q.setOptC(pathStr(opts, 2));
                    q.setOptD(pathStr(opts, 3));
                }
                if (!StringUtils.hasText(q.getQCode())) continue;
                // 检查是否已存在
                Long exist = questionMapper.selectCount(
                        new LambdaQueryWrapper<Question>().eq(Question::getQCode, q.getQCode()));
                if (exist != null && exist > 0) continue;

                toInsert.add(q);
            }
            for (Question q : toInsert) {
                questionMapper.insert(q);
            }
            log.info("导入题库成功：{} 条", toInsert.size());
            return toInsert.size();
        } catch (Exception e) {
            log.error("导入题库失败", e);
            throw new RuntimeException("导入题库失败: " + e.getMessage());
        }
    }

    private String pathStr(JsonNode node, String field) {
        JsonNode n = node.get(field);
        return n == null || n.isNull() ? "" : n.asText();
    }

    private String pathStr(JsonNode node, int idx) {
        JsonNode n = node.get(idx);
        return n == null || n.isNull() ? "" : n.asText();
    }
}
