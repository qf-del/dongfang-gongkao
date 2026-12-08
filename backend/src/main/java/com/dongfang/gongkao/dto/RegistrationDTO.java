package com.dongfang.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 报名/咨询 DTO
 */
@Data
public class RegistrationDTO {

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过 50")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "1[3-9]\\d{9}", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "学校年级不能为空")
    private String schoolGrade;

    @NotBlank(message = "考试方向不能为空")
    private String examDirection;

    @NotBlank(message = "班型不能为空")
    private String classType;

    private String contactTime;

    @Size(max = 500, message = "备注最多 500 字")
    private String remark;
}
