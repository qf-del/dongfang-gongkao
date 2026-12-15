package com.dongfang.gongkao.controller;

import com.dongfang.gongkao.common.ApiResponse;
import com.dongfang.gongkao.security.AuthContext;
import com.dongfang.gongkao.service.PkService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 多人 PK 接口（3~5 人同房）：创建、加入、开始、轮询状态、提交答案
 */
@RestController
@RequestMapping("/api/pk")
public class PkController {

    private final PkService pkService;

    public PkController(PkService pkService) {
        this.pkService = pkService;
    }

    @PostMapping("/create")
    public ApiResponse<Map<String, Object>> create(@RequestBody(required = false) Map<String, Object> body) {
        Integer maxPlayers = body == null || body.get("maxPlayers") == null
                ? null : ((Number) body.get("maxPlayers")).intValue();
        return ApiResponse.ok(pkService.create(AuthContext.require(), maxPlayers));
    }

    @PostMapping("/join")
    public ApiResponse<Map<String, Object>> join(@RequestBody Map<String, String> body) {
        String code = body == null ? null : body.get("code");
        if (code == null || !code.matches("\\d{6}")) {
            return ApiResponse.fail(400, "请输入 6 位房间号");
        }
        return ApiResponse.ok(pkService.join(AuthContext.require(), code));
    }

    @PostMapping("/{code}/start")
    public ApiResponse<Map<String, Object>> start(@PathVariable String code) {
        return ApiResponse.ok(pkService.start(AuthContext.require(), code));
    }

    @GetMapping("/{code}")
    public ApiResponse<Map<String, Object>> state(@PathVariable String code) {
        return ApiResponse.ok(pkService.state(AuthContext.require(), code));
    }

    @PostMapping("/{code}/answer")
    public ApiResponse<Map<String, Object>> answer(@PathVariable String code, @RequestBody Map<String, Object> body) {
        int index = body.get("index") == null ? -1 : ((Number) body.get("index")).intValue();
        String chosen = body.get("chosen") == null ? "" : String.valueOf(body.get("chosen"));
        return ApiResponse.ok(pkService.answer(AuthContext.require(), code, index, chosen));
    }
}
