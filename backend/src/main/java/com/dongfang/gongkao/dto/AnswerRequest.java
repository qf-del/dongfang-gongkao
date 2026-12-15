package com.dongfang.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 提交答案请求 */
public class AnswerRequest {

    @NotNull(message = "题目 ID 不能为空")
    private Long questionId;

    @NotBlank(message = "答案不能为空")
    private String chosen;

    private Integer costMs = 0;

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getChosen() {
        return chosen;
    }

    public void setChosen(String chosen) {
        this.chosen = chosen;
    }

    public Integer getCostMs() {
        return costMs;
    }

    public void setCostMs(Integer costMs) {
        this.costMs = costMs;
    }
}
