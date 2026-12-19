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

import java.util.ArrayList;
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
    public ApiResponse<Map<String, Object>> jobs(@RequestParam(required = false) Integer year,
                                                 @RequestParam(required = false) String keyword,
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
        List<String> majorList = majorTerms(major);
        long total = jobPostMapper.count(year, keyword, dept, edu, place, null, majorList, nature, political, level);
        List<JobPost> list = jobPostMapper.search(year, keyword, dept, edu, place, null, majorList, nature, political, level,
                (pageNum - 1) * pageSize, pageSize);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", total);
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        data.put("list", list);
        data.put("year", year);
        data.put("yearOptions", jobPostMapper.yearOptions());
        data.put("eduOptions", jobPostMapper.eduOptions(year));
        data.put("allCount", jobPostMapper.countAll());
        data.put("yearCount", jobPostMapper.countByYear(year != null ? year : 2027));
        data.put("majorTerms", majorList);
        return ApiResponse.ok(data);
    }

    /**
     * 岗位筛选下拉候选：field = dept（部门）/ place（工作地点）/ post（职位名称）/ major（专业）。
     * 返回按职位数倒序的候选，支持 kw 模糊过滤，供前端可搜索下拉使用。
     */
    @GetMapping("/jobs/options")
    public ApiResponse<List<Map<String, Object>>> jobOptions(@RequestParam(required = false) Integer year,
                                                             @RequestParam(defaultValue = "dept") String field,
                                                             @RequestParam(required = false) String kw,
                                                             @RequestParam(defaultValue = "60") int limit) {
        String col = switch (field) {
            case "dept" -> "dept_name";
            case "place" -> "work_place";
            case "post" -> "post_name";
            case "major" -> "major";
            case "bureau" -> "bureau";
            default -> null;
        };
        if (col == null) return ApiResponse.ok(List.of());
        if (limit < 1 || limit > 200) limit = 60;
        // 专业一列是「本科：历史学（060101）、政治学…」这类长文本，直接分组无意义，改按常见专业大类统计
        if ("major".equals(field)) return ApiResponse.ok(majorBuckets(year, limit));
        return ApiResponse.ok(jobPostMapper.optionList(year, col, kw, limit));
    }

    /** 专业大类候选：名称 → 统计用关键词（与筛选时的匹配词保持一致） */
    private static final String[][] MAJOR_BUCKETS = {
            {"计算机类", "计算机"}, {"法学类", "法学"}, {"经济学类", "经济学"}, {"会计学", "会计"},
            {"汉语言文学", "汉语言文学"}, {"数学类", "数学"}, {"电子信息类", "电子信息"}, {"工商管理类", "工商管理"}
    };

    private List<Map<String, Object>> majorBuckets(Integer year, int limit) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (String[] b : MAJOR_BUCKETS) {
            long c = jobPostMapper.countByMajorKw(year, b[1]);
            if (c <= 0) continue;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", b[0]);
            row.put("value", c);
            out.add(row);
        }
        out.sort((x, y) -> Long.compare((Long) y.get("value"), (Long) x.get("value")));
        return out.size() > limit ? out.subList(0, limit) : out;
    }

    /**
     * 专业匹配词展开：输入「计算机类 / 计算机科学与技术 / 软件工程」等，都能命中岗位表里的大类或小类写法。
     * 规则：按分隔符拆成多个词；每个词补一条去掉「类 / 专业」的写法；再取专业名主干（如 计算机科学与技术 → 计算机）。
     */
    private static List<String> majorTerms(String major) {
        List<String> out = new ArrayList<>();
        if (major == null || major.isBlank()) return out;
        String[] parts = major.split("[,，、;；/|+]+|\\s+");
        for (String raw : parts) {
            String t = raw.trim();
            if (t.isEmpty()) continue;
            addTerm(out, t);
            if (t.length() > 2 && t.endsWith("类")) addTerm(out, t.substring(0, t.length() - 1));
            else if (t.length() > 3 && t.endsWith("专业")) addTerm(out, t.substring(0, t.length() - 2));
            String stem = t.split("科学|技术|工程|与管理|管理|与|及|类|专业|等")[0].trim();
            if (stem.length() >= 2) addTerm(out, stem);
        }
        if (out.size() > 8) return out.subList(0, 8);
        return out;
    }

    private static void addTerm(List<String> out, String t) {
        if (t != null && !t.isBlank() && !out.contains(t)) out.add(t);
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
