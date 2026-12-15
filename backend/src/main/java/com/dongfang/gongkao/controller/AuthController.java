package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.ApiResponse;
import com.dongfang.gongkao.dto.*;
import com.dongfang.gongkao.security.AuthContext;
import com.dongfang.gongkao.security.AuthUser;
import com.dongfang.gongkao.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证接口：验证码、登录、注册、个人信息
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 发送邮箱验证码 */
    @PostMapping("/send-code")
    public ApiResponse<Map<String, Object>> sendCode(@Valid @RequestBody SendCodeRequest request) {
        String scene = request.getScene() == null ? "LOGIN" : request.getScene().toUpperCase();
        return ApiResponse.ok("验证码已发送", authService.sendCode(request.getEmail(), scene));
    }

    /** 发送短信验证码（未接入真实短信通道时为演示模式，验证码直接回显） */
    @PostMapping("/send-sms-code")
    public ApiResponse<Map<String, Object>> sendSmsCode(@Valid @RequestBody SendSmsCodeRequest request) {
        String scene = request.getScene() == null ? "LOGIN" : request.getScene().toUpperCase();
        return ApiResponse.ok("验证码已发送", authService.sendSmsCode(request.getPhone(), scene));
    }

    /** 手机号 + 短信验证码登录（手机号首次登录自动创建学员账号） */
    @PostMapping("/login/phone")
    public ApiResponse<LoginResult> loginByPhone(@Valid @RequestBody SmsLoginRequest request) {
        return ApiResponse.ok("登录成功", authService.loginByPhone(request));
    }

    /** 邮箱验证码登录（未注册邮箱自动创建学员账号） */
    @PostMapping("/login/email")
    public ApiResponse<LoginResult> loginByEmail(@Valid @RequestBody EmailLoginRequest request) {
        return ApiResponse.ok("登录成功", authService.loginByEmail(request));
    }

    /** 账号密码登录 */
    @PostMapping("/login/password")
    public ApiResponse<LoginResult> loginByPassword(@Valid @RequestBody PasswordLoginRequest request) {
        return ApiResponse.ok("登录成功", authService.loginByPassword(request));
    }

    /** 管理后台入口登录：只校验管理口令，通过后即获得 ADMIN 权限 */
    @PostMapping("/login/admin")
    public ApiResponse<LoginResult> loginAsAdmin(@Valid @RequestBody AdminLoginRequest request) {
        return ApiResponse.ok("已进入管理后台", authService.loginAsAdmin(request));
    }

    /** 注册 */
    @PostMapping("/register")
    public ApiResponse<LoginResult> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok("注册成功", authService.register(request));
    }

    /** 当前登录用户信息 */
    @GetMapping("/me")
    public ApiResponse<AuthUser> me() {
        return ApiResponse.ok(AuthContext.require());
    }

    /** 修改昵称/手机号 */
    @PutMapping("/profile")
    public ApiResponse<Void> updateProfile(@RequestBody Map<String, String> body) {
        authService.updateProfile(AuthContext.require(), body.get("nickname"), body.get("phone"));
        return ApiResponse.ok("资料已更新", null);
    }
}
