package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.ApiResponse;
import com.dongfang.gongkao.dto.RegistrationRequest;
import com.dongfang.gongkao.entity.Registration;
import com.dongfang.gongkao.security.AuthContext;
import com.dongfang.gongkao.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学员端报名接口
 */
@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    /** 提交报名 */
    @PostMapping
    public ApiResponse<Registration> submit(@Valid @RequestBody RegistrationRequest request) {
        return ApiResponse.ok("报名已提交，等待审核", registrationService.submit(AuthContext.require(), request));
    }

    /** 我的报名记录 */
    @GetMapping("/my")
    public ApiResponse<List<Registration>> my() {
        return ApiResponse.ok(registrationService.myRegistrations(AuthContext.require()));
    }

    /** 我的审核流水 */
    @GetMapping("/{id}/audit")
    public ApiResponse<List<Map<String, Object>>> audit(@PathVariable Long id) {
        return ApiResponse.ok(registrationService.auditTrail(id));
    }
}
