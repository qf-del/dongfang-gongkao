package com.dongfang.gongkao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 题库实体 —— 对应原 questions.json 每一条
 */
@Data
@TableName("t_question")
public class Question implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 题目编号，如 cs-01 / gk-q_fig_1_1_1 */
    private String qCode;

    /** changshi/yanyu/shuliang/panduan/ziliao */
    private String module;

    /** 考点/章节，如 "第一章 规则图形类" */
    private String point;

    /** 题干 */
    private String stem;

    /** 选项 A */
    private String optA;

    /** 选项 B */
    private String optB;

    /** 选项 C */
    private String optC;

    /** 选项 D */
    private String optD;

    /** 正确答案 0=A 1=B 2=C 3=D */
    private Integer answer;

    /** 解析 */
    private String analysis;

    /** 图片相对路径 */
    private String image;

    private LocalDateTime createdAt;

    /** 返回前端时拼成 options 数组 */
    @TableField(exist = false)
    private String[] options;
}
