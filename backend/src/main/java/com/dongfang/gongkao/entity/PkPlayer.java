package com.dongfang.gongkao.entity;

import java.time.LocalDateTime;

/** 多人 PK 房间内的参赛者，对应 pk_player 表 */
public class PkPlayer {

    private Long id;
    private Long roomId;
    private Long userId;
    private String name;
    private Integer score;
    /** 已答到第几题（0 表示还没答） */
    private Integer qIdx;
    private Integer finished;
    private LocalDateTime joinedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getQIdx() {
        return qIdx;
    }

    public void setQIdx(Integer qIdx) {
        this.qIdx = qIdx;
    }

    public Integer getFinished() {
        return finished;
    }

    public void setFinished(Integer finished) {
        this.finished = finished;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
