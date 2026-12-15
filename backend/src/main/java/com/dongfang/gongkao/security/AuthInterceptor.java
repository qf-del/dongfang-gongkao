package com.dongfang.gongkao.security;

import com.dongfang.gongkao.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * JWT 认证拦截器：
 * 1) 解析 Authorization: Bearer <token>，写入 AuthContext；
 * 2) /api/admin/** 额外校验 ADMIN 角色，实现接口级防越权。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        String token = null;
        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7).trim();
        }
        if (token == null || token.isEmpty()) {
            return reject(response, 401, "未登录或登录已过期");
        }
        AuthUser user;
        try {
            user = jwtUtil.parse(token);
        } catch (Exception e) {
            log.debug("JWT 解析失败: {}", e.getMessage());
            return reject(response, 401, "登录凭证无效或已过期，请重新登录");
        }
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/admin") && !user.isAdmin()) {
            return reject(response, 403, "无权限访问管理端接口");
        }
        AuthContext.set(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }

    private boolean reject(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        // 直接拼装最小 JSON，避免拦截器阶段依赖具体序列化实现（Spring Boot 4 默认 Jackson 3）
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}");
        return false;
    }
}
