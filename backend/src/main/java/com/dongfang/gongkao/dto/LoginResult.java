package com.dongfang.gongkao.dto;

/** 登录成功后返回给前端的凭证信息 */
public record LoginResult(String token, Long userId, String email, String nickname, String role, long expireIn) {
}
