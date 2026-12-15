package com.dongfang.gongkao.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码摘要工具：SHA-256(固定盐 + 明文)，与 sql/init.sql 中的初始化算法保持一致。
 */
public final class PasswordUtil {

    private static final String SALT = "dongfang-gongkao";

    private PasswordUtil() {
    }

    public static String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((SALT + raw).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }

    public static boolean matches(String raw, String hashed) {
        return hashed != null && hashed.equalsIgnoreCase(hash(raw));
    }
}
