package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.Result;
import com.dongfang.gongkao.dto.LoginDTO;
import com.dongfang.gongkao.entity.User;
import com.dongfang.gongkao.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录登记 Controller —— 原 Node 版 POST /api/auth/login
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        User u = userService.loginOrRegister(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("id", "U" + String.format("%04d", u.getId()));
        return Result.ok("登记成功", data);
    }
}
