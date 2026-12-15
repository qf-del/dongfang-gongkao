package com.dongfang.gongkao.entity;

import java.time.LocalDateTime;

/** 多人 PK 房间（3~5 人），对应 pk_room 表 */
public class PkRoom {

    private Long id;
    private String code;
    private Long ownerId;
    /** 题目 ID 列表，逗号分隔，房间内所有人题目与顺序一致 */
    private String questionIds;
    private Integer maxPlayers;
    /** WAITING 等人 / PLAYING 对战中 / FINISHED 已结束 */
    private String status;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getQuestionIds() {
        return questionIds;
    }

    public void setQuestionIds(String questionIds) {
        this.questionIds = questionIds;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(Integer maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
