package com.dongfang.gongkao;

import com.dongfang.gongkao.security.AuthUser;
import com.dongfang.gongkao.security.JwtUtil;
import com.dongfang.gongkao.security.PasswordUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 核心工具类单元测试：JWT 签发解析、密码摘要
 */
class JwtUtilTest {

    private static final String SECRET = "unit-test-secret-key-must-be-long-enough-for-hmac-sha";

    @Test
    @DisplayName("JWT 签发后可正确解析出用户身份与角色")
    void shouldParseToken() {
        JwtUtil util = new JwtUtil(SECRET, 24);
        String token = util.generate(1L, "admin@dongfang.com", "系统管理员", "ADMIN");

        AuthUser user = util.parse(token);

        assertEquals(1L, user.id());
        assertEquals("admin@dongfang.com", user.email());
        assertEquals("系统管理员", user.nickname());
        assertTrue(user.isAdmin());
    }

    @Test
    @DisplayName("被篡改的 token 解析时抛出异常")
    void shouldRejectTamperedToken() {
        JwtUtil util = new JwtUtil(SECRET, 24);
        String token = util.generate(2L, "student@dongfang.com", "钱飞", "STUDENT");
        String[] parts = token.split("\\.");
        // 篡改 payload 中间一位，签名校验应失败
        char[] payload = parts[1].toCharArray();
        payload[payload.length / 2] = payload[payload.length / 2] == 'A' ? 'B' : 'A';
        String tampered = parts[0] + "." + new String(payload) + "." + parts[2];
        assertThrows(Exception.class, () -> util.parse(tampered));
    }

    @Test
    @DisplayName("过期 token 解析失败")
    void shouldRejectExpiredToken() {
        JwtUtil util = new JwtUtil(SECRET, 0);
        String token = util.generate(3L, "expired@dongfang.com", "过期用户", "STUDENT");
        assertThrows(Exception.class, () -> util.parse(token));
    }

    @Test
    @DisplayName("密码摘要与 init.sql 中的 SHA-256 算法一致")
    void shouldHashPasswordConsistently() {
        String hashed = PasswordUtil.hash("Admin@123");
        assertEquals(64, hashed.length());
        assertTrue(PasswordUtil.matches("Admin@123", hashed));
        assertFalse(PasswordUtil.matches("wrong", hashed));
    }
}
