package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.Result;
import com.dongfang.gongkao.dto.RegistrationDTO;
import com.dongfang.gongkao.entity.Registration;
import com.dongfang.gongkao.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报名/咨询 Controller —— 原 Node 版 /api/registration/*
 */
@RestController
@RequestMapping("/api/registration")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    /** 提交报名 */
    @PostMapping("/submit")
    public Result<Map<String, Object>> submit(@Valid @RequestBody RegistrationDTO dto) {
        Registration r = registrationService.submit(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("id", r.getRegCode());
        data.put("seq", r.getSeq());
        return Result.ok("报名成功", data);
    }

    /** 列表查询 */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String classType,
            @RequestParam(defaultValue = "") String examDirection,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int pageSize) {
        List<Registration> list = registrationService.list(keyword, classType, examDirection, page, pageSize);
        long total = registrationService.count();
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        data.put("data", list);
        return Result.ok(data);
    }

    /** 统计 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(registrationService.stats());
    }

    /** 修改状态 */
    @PatchMapping("/status")
    public Result<Registration> updateStatus(@RequestBody Map<String, String> body) {
        String id = body.get("id");
        String status = body.get("status");
        Registration r = registrationService.updateStatus(id, status);
        if (r == null) return Result.fail(404, "没有这条记录");
        return Result.ok(r);
    }
}
