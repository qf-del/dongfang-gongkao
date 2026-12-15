package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.ApiResponse;
import com.dongfang.gongkao.common.PageResult;
import com.dongfang.gongkao.dto.ReviewRequest;
import com.dongfang.gongkao.entity.Announcement;
import com.dongfang.gongkao.entity.Question;
import com.dongfang.gongkao.entity.Registration;
import com.dongfang.gongkao.entity.User;
import com.dongfang.gongkao.mapper.AnnouncementMapper;
import com.dongfang.gongkao.mapper.UserMapper;
import com.dongfang.gongkao.security.AuthContext;
import com.dongfang.gongkao.service.QuestionService;
import com.dongfang.gongkao.service.RegistrationService;
import com.dongfang.gongkao.service.StatsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 管理端接口：全部挂在 /api/admin/** 下，由 AuthInterceptor 统一做 ADMIN 角色校验。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final RegistrationService registrationService;
    private final QuestionService questionService;
    private final StatsService statsService;
    private final UserMapper userMapper;
    private final AnnouncementMapper announcementMapper;

    public AdminController(RegistrationService registrationService, QuestionService questionService,
                           StatsService statsService, UserMapper userMapper,
                           AnnouncementMapper announcementMapper) {
        this.registrationService = registrationService;
        this.questionService = questionService;
        this.statsService = statsService;
        this.userMapper = userMapper;
        this.announcementMapper = announcementMapper;
    }

    // ---------------- 报名管理 ----------------

    @GetMapping("/registrations")
    public ApiResponse<PageResult<Registration>> registrations(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String targetPost,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(registrationService.page(keyword, status, college, targetPost, pageNum, pageSize));
    }

    @GetMapping("/registrations/colleges")
    public ApiResponse<List<String>> colleges() {
        return ApiResponse.ok(registrationService.colleges());
    }

    /** 审核：状态机流转（PENDING → APPROVED/REJECTED） */
    @PostMapping("/registrations/{id}/review")
    public ApiResponse<Registration> review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok("审核完成",
                registrationService.review(id, request.getStatus().toUpperCase(), request.getRemark(), AuthContext.require()));
    }

    /** Excel 导出（按当前筛选条件） */
    @GetMapping("/registrations/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) String college,
                                         @RequestParam(required = false) String targetPost) {
        byte[] bytes = registrationService.exportExcel(keyword, status, college, targetPost);
        String filename = URLEncoder.encode("东方公考报名名单.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    // ---------------- 学员管理 ----------------

    @GetMapping("/users")
    public ApiResponse<PageResult<User>> users(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String role,
                                              @RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize) {
        int offset = Math.max(0, (pageNum - 1) * pageSize);
        long total = userMapper.countPage(keyword, role, null);
        List<User> list = userMapper.page(keyword, role, null, offset, pageSize);
        return ApiResponse.ok(new PageResult<>(total, pageNum, pageSize, list));
    }

    // ---------------- 题库管理 ----------------

    @GetMapping("/questions")
    public ApiResponse<PageResult<Question>> questions(@RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String category,
                                                       @RequestParam(required = false) Integer difficulty,
                                                       @RequestParam(defaultValue = "1") int pageNum,
                                                       @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(questionService.page(keyword, category, difficulty, null, pageNum, pageSize));
    }

    @PostMapping("/questions")
    public ApiResponse<Question> createQuestion(@RequestBody Question question) {
        questionService.create(question);
        return ApiResponse.ok("题目已新增", question);
    }

    @PutMapping("/questions/{id}")
    public ApiResponse<Void> updateQuestion(@PathVariable Long id, @RequestBody Question question) {
        question.setId(id);
        questionService.update(question);
        return ApiResponse.ok("题目已更新", null);
    }

    @DeleteMapping("/questions/{id}")
    public ApiResponse<Void> deleteQuestion(@PathVariable Long id) {
        questionService.delete(id);
        return ApiResponse.ok("题目已删除", null);
    }

    // ---------------- 看板 & 公告 ----------------

    @GetMapping("/stats/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(statsService.dashboard());
    }

    @PostMapping("/announcements")
    public ApiResponse<Void> publish(@RequestBody Announcement announcement) {
        announcement.setPublisher(AuthContext.require().nickname());
        announcementMapper.insert(announcement);
        return ApiResponse.ok("公告已发布", null);
    }
}
