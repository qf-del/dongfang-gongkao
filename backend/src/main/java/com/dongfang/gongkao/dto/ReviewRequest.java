package com.dongfang.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 管理员审核请求：APPROVED / REJECTED */
public class ReviewRequest {

    @NotBlank(message = "审核结果不能为空")
    private String status;

    @Size(max = 255, message = "审核意见过长")
    private String remark;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
