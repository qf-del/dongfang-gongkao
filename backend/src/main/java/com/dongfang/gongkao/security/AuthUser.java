package com.dongfang.gongkao.security;

/**
 * 登录上下文中的当前用户（由 JWT 解析得到）
 */
public record AuthUser(Long id, String email, String nickname, String role) {

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
