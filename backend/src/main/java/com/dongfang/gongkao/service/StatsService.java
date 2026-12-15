package com.dongfang.gongkao.service;

import com.dongfang.gongkao.mapper.PracticeRecordMapper;
import com.dongfang.gongkao.mapper.QuestionMapper;
import com.dongfang.gongkao.mapper.RegistrationMapper;
import com.dongfang.gongkao.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据看板聚合服务：把报名、题库、刷题三类指标汇总成 ECharts 可直接消费的结构
 */
@Service
public class StatsService {

    private final UserMapper userMapper;
    private final RegistrationMapper registrationMapper;
    private final QuestionMapper questionMapper;
    private final PracticeRecordMapper recordMapper;

    public StatsService(UserMapper userMapper, RegistrationMapper registrationMapper,
                        QuestionMapper questionMapper, PracticeRecordMapper recordMapper) {
        this.userMapper = userMapper;
        this.registrationMapper = registrationMapper;
        this.questionMapper = questionMapper;
        this.recordMapper = recordMapper;
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("studentCount", userMapper.countStudents());

        List<Map<String, Object>> byStatus = registrationMapper.countByStatus();
        long pending = 0, approved = 0, rejected = 0, total = 0;
        for (Map<String, Object> row : byStatus) {
            long value = ((Number) row.get("value")).longValue();
            total += value;
            switch (String.valueOf(row.get("name"))) {
                case "PENDING" -> pending = value;
                case "APPROVED" -> approved = value;
                case "REJECTED" -> rejected = value;
                default -> { }
            }
        }
        Map<String, Object> summary = new HashMap<>();
        summary.put("registrationTotal", total);
        summary.put("pending", pending);
        summary.put("approved", approved);
        summary.put("rejected", rejected);
        summary.put("questionCount", questionMapper.countPage(null, null, null, 1));
        data.put("summary", summary);

        // 状态饼图：中文标签
        List<Map<String, Object>> statusPie = new ArrayList<>();
        statusPie.add(Map.of("name", "待审核", "value", pending));
        statusPie.add(Map.of("name", "已通过", "value", approved));
        statusPie.add(Map.of("name", "已驳回", "value", rejected));
        data.put("statusPie", statusPie);
        data.put("collegeBar", registrationMapper.countByCollege());
        data.put("registrationTrend", registrationMapper.countTrend7Days());
        data.put("categoryPie", questionMapper.countByCategory());

        long answerTotal = recordMapper.countAll();
        long answerCorrect = recordMapper.countAllCorrect();
        Map<String, Object> practice = new HashMap<>();
        practice.put("totalAnswer", answerTotal);
        practice.put("accuracy", answerTotal == 0 ? 0 : Math.round(answerCorrect * 1000.0 / answerTotal) / 10.0);
        practice.put("activeUsers", recordMapper.countActiveUsers());
        data.put("practice", practice);
        return data;
    }
}
