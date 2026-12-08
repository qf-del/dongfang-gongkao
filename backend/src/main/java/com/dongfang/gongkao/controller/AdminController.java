package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.Result;
import com.dongfang.gongkao.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 后台管理 Controller —— X-Admin-Password 鉴权（复用原 Node 版口径）
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final QuestionService questionService;

    @Value("${app.admin-password}")
    private String adminPassword;

    private boolean checkAdmin(String header) {
        return adminPassword != null && adminPassword.equals(header);
    }

    /** 健康检查 */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("ok", true);
        data.put("service", "东方公考 Spring Boot 后端");
        data.put("time", java.time.LocalDateTime.now().toString());
        return Result.ok(data);
    }

    /**
     * 从原 Node 版 questions.json 导入题库
     * 用法：curl -H "X-Admin-Password: 12345678" "http://localhost:8080/api/admin/questions/import?file=E:/path/questions.json"
     */
    @PostMapping("/questions/import")
    public Result<Map<String, Object>> importQuestions(
            @RequestHeader("X-Admin-Password") String pwd,
            @RequestParam String file) {
        if (!checkAdmin(pwd)) return Result.forbidden("无权限访问");
        File f = new File(file);
        if (!f.exists()) return Result.fail(400, "文件不存在: " + file);
        int n = questionService.importFromJsonFile(file);
        return Result.ok("导入成功", Map.of("imported", n));
    }
}
