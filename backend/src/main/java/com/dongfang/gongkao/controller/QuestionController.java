package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.Result;
import com.dongfang.gongkao.entity.Question;
import com.dongfang.gongkao.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 题库 Controller
 * 对应原 Node 版的 GET /api/questions
 */
@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    /** 查询全部或按模块：GET /api/questions?module=changshi */
    @GetMapping
    public Result<List<Question>> list(@RequestParam(defaultValue = "all") String module) {
        List<Question> list = questionService.list(module);
        return Result.ok(list);
    }

    /** 单题：GET /api/questions/{id} */
    @GetMapping("/{id}")
    public Result<Question> getById(@PathVariable Long id) {
        Question q = questionService.getById(id);
        if (q == null) return Result.fail(404, "题目不存在");
        q.setOptions(new String[]{
                q.getOptA(), q.getOptB(), q.getOptC(), q.getOptD()
        });
        return Result.ok(q);
    }
}
