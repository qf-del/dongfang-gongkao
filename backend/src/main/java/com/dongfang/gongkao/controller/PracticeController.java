package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.ApiResponse;
import com.dongfang.gongkao.dto.AnswerRequest;
import com.dongfang.gongkao.dto.AnswerResult;
import com.dongfang.gongkao.entity.Question;
import com.dongfang.gongkao.security.AuthContext;
import com.dongfang.gongkao.service.PracticeService;
import com.dongfang.gongkao.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 刷题接口：抽题、判题、错题本、个人统计
 */
@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    private final QuestionService questionService;
    private final PracticeService practiceService;

    public PracticeController(QuestionService questionService, PracticeService practiceService) {
        this.questionService = questionService;
        this.practiceService = practiceService;
    }

    /** 随机抽题组卷（可按模块、小板块、难度筛选） */
    @GetMapping("/questions")
    public ApiResponse<List<Question>> questions(@RequestParam(required = false) String category,
                                                 @RequestParam(required = false) String sub,
                                                 @RequestParam(required = false) Integer difficulty,
                                                 @RequestParam(defaultValue = "5") int limit) {
        return ApiResponse.ok(questionService.randomPick(category, sub, difficulty, limit));
    }

    /** 提交答案 */
    @PostMapping("/answer")
    public ApiResponse<AnswerResult> answer(@Valid @RequestBody AnswerRequest request) {
        return ApiResponse.ok(practiceService.answer(AuthContext.require(), request));
    }

    /** 我的错题本 */
    @GetMapping("/wrong-book")
    public ApiResponse<Map<String, Object>> wrongBook(@RequestParam(defaultValue = "1") int pageNum,
                                                      @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(practiceService.wrongBook(AuthContext.require(), pageNum, pageSize));
    }

    /** 我的刷题统计 */
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        return ApiResponse.ok(practiceService.myStats(AuthContext.require()));
    }

    /** 五大模块卡片：题量、我的已答数与正确率 */
    @GetMapping("/modules")
    public ApiResponse<List<Map<String, Object>>> modules() {
        return ApiResponse.ok(practiceService.modules(AuthContext.require()));
    }
}
