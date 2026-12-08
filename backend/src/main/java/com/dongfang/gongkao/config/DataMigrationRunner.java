package com.dongfang.gongkao.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dongfang.gongkao.entity.Question;
import com.dongfang.gongkao.service.QuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 启动时自动迁移题库 —— 从原 Node 版 questions.json 导入 MySQL
 * 避免每次手工调 /api/admin/questions/import
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DataMigrationRunner implements CommandLineRunner {

    private final QuestionService questionService;

    @Value("${app.static-dir:./backend/src/main/resources/static}")
    private String staticDir;

    @Override
    public void run(String... args) {
        try {
            long existing = questionService.list("all").size();
            if (existing > 0) {
                log.info("题库已存在 {} 条，跳过自动迁移", existing);
                return;
            }
            // 尝试找 questions.json（按常见路径）
            String[] candidates = {
                    "../前端/公考新站/public/data/questions.json",
                    "../网页源码/合并后端/public/data/questions.json",
                    "classpath:static/data/questions.json",
                    "./questions.json"
            };
            for (String p : candidates) {
                File f = new File(p);
                if (!f.exists()) continue;
                int n = questionService.importFromJsonFile(f.getAbsolutePath());
                log.info("✅ 题库自动迁移成功：从 {} 导入 {} 条", p, n);
                return;
            }
            log.warn("⚠️ 未找到 questions.json，请手工执行：POST /api/admin/questions/import?file=<questions.json 绝对路径>");
        } catch (Exception e) {
            log.warn("题库自动迁移跳过（MySQL 可能未启动）：{}", e.getMessage());
        }
    }
}
