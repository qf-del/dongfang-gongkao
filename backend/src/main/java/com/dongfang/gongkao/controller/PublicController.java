package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.ApiResponse;
import com.dongfang.gongkao.dto.RegistrationRequest;
import com.dongfang.gongkao.entity.Announcement;
import com.dongfang.gongkao.entity.JobPost;
import com.dongfang.gongkao.entity.Registration;
import com.dongfang.gongkao.mapper.AnnouncementMapper;
import com.dongfang.gongkao.mapper.JobPostMapper;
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
    private final JobPostMapper jobPostMapper;
    private final RegistrationService registrationService;

    public PublicController(AnnouncementMapper announcementMapper,
                            QuestionMapper questionMapper,
                            JobPostMapper jobPostMapper,
                            RegistrationService registrationService) {
        this.announcementMapper = announcementMapper;
        this.questionMapper = questionMapper;
        this.jobPostMapper = jobPostMapper;
        this.registrationService = registrationService;
    }

    /** 招考职位查询：按关键词、学历、工作地点、专业等筛选，分页返回 */
    @GetMapping("/jobs")
    public ApiResponse<Map<String, Object>> jobs(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String dept,
                                                 @RequestParam(required = false) String edu,
                                                 @RequestParam(required = false) String place,
                                                 @RequestParam(required = false) String major,
                                                 @RequestParam(required = false) String nature,
                                                 @RequestParam(required = false) String political,
                                                 @RequestParam(required = false) String level,
                                                 @RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
        if (pageNum < 1) pageNum = 1;
        if (pageSize < 1 || pageSize > 50) pageSize = 10;
        long total = jobPostMapper.count(keyword, dept, edu, place, major, nature, political, level);
        List<JobPost> list = jobPostMapper.search(keyword, dept, edu, place, major, nature, political, level,
                (pageNum - 1) * pageSize, pageSize);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", total);
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        data.put("list", list);
        data.put("eduOptions", jobPostMapper.eduOptions());
        data.put("allCount", jobPostMapper.countAll());
        return ApiResponse.ok(data);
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
