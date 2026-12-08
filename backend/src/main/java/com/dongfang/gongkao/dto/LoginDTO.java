package com.dongfang.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 前端刷题/登录登记 DTO
 */
@Data
public class LoginDTO {

    @NotBlank(message = "姓名不能为空")
    @Size(max = 20, message = "姓名长度不能超过 20")
    private String name;

    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "\\d{6,12}", message = "学号需为 6-12 位数字")
    private String no;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "1[3-9]\\d{9}", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "学院不能为空")
    private String college;

    @NotBlank(message = "专业不能为空")
    private String major;

    private String grade;
    private String cls;
}
