package com.dongfang.gongkao.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 管理后台入口：只需要管理口令。
 * 口令由后端校验，通过后以系统管理员账号签发 ADMIN 角色的 token。
 */
public class AdminLoginRequest {

    @NotBlank(message = "管理口令不能为空")
    private String gateCode;

    public String getGateCode() {
        return gateCode;
    }

    public void setGateCode(String gateCode) {
        this.gateCode = gateCode;
    }
}
