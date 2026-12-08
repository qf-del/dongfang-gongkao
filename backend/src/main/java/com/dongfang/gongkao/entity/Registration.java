package com.dongfang.gongkao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 报名/咨询记录（原 registration）
 */
@Data
@TableName("t_registration")
public class Registration implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String regCode;       // R0001
    private Integer seq;

    private String name;
    private String phone;
    private String schoolGrade;
    private String examDirection;
    private String classType;
    private String contactTime;
    private String remark;

    private String status;        // 待联系 / 已联系 / 已报名
    private LocalDateTime submittedAt;
}
