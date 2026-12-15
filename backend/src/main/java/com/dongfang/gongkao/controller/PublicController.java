package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.ApiResponse;
import com.dongfang.gongkao.dto.RegistrationRequest;
import com.dongfang.gongkao.entity.Announcement;
import com.dongfang.gongkao.entity.Registration;
import com.dongfang.gongkao.mapper.AnnouncementMapper;
import com.dongfang.gongkao.mapper.QuestionMapper;
import com.dongfang.gongkao.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 公开接口：无需登录即可访问（公告、健康检查、题库规模、免登录报名）
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final AnnouncementMapper announcementMapper;
    private final QuestionMapper questionMapper;
    private final RegistrationService registrationService;

    public PublicController(AnnouncementMapper announcementMapper,
                            QuestionMapper questionMapper,
                            RegistrationService registrationService) {
        this.announcementMapper = announcementMapper;
        this.questionMapper = questionMapper;
        this.registrationService = registrationService;
    }

    @GetMapping("/announcements")
    public ApiResponse<List<Announcement>> announcements() {
        return ApiResponse.ok(announcementMapper.latest(5));
    }

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.ok("UP");
    }

    /** 站点概览：题库总量与模块数，供首页展示 */
    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> summary() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("questionCount", questionMapper.countEnabled());
        data.put("moduleCount", questionMapper.countByCategory().size());
        return ApiResponse.ok(data);
    }

    /** 免登录报名：把链接发给同学，填完即进入后台待审核 */
    @PostMapping("/registrations")
    public ApiResponse<Registration> apply(@Valid @RequestBody RegistrationRequest request) {
        return ApiResponse.ok("报名已提交，等待审核", registrationService.submitPublic(request));
    }
}
