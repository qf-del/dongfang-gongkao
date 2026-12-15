package com.dongfang.gongkao.dto;

/** 判题结果（含解析，答对答错都返回便于复盘） */
public record AnswerResult(boolean correct, String answer, String analysis) {
}
