package com.dongfang.gongkao.security;

import com.dongfang.gongkao.common.BusinessException;

/**
 * 当前请求的登录用户持有器（ThreadLocal，请求结束由拦截器清理）
 */
public final class AuthContext {

    private static final ThreadLocal<AuthUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(AuthUser user) {
        HOLDER.set(user);
    }

    public static AuthUser get() {
        return HOLDER.get();
    }

    public static AuthUser require() {
        AuthUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return user;
    }

    public static void requireAdmin() {
        if (!require().isAdmin()) {
            throw new BusinessException(403, "无权限访问该资源");
        }
    }

    public static void clear() {
        HOLDER.remove();
    }
}
