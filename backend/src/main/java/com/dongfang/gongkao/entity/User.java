package com.dongfang.gongkao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户（前端刷题登记）
 */
@Data
@TableName("t_user")
public class User implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String uCode;       // 学号
    private String name;
    private String phone;
    private String college;
    private String major;
    private String grade;
    private String cls;

    private LocalDateTime firstAt;
    private LocalDateTime lastAt;
    private Integer loginCount;
}
