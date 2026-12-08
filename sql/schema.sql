-- =====================================================================
-- 东方公考 题库增强版 —— MySQL 8 数据库初始化脚本
-- 字符集：utf8mb4 （评分表硬性要求）
-- 使用：mysql -u root -p < schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS gongkao_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE gongkao_db;

-- ============ 1. 题库表（315 题，含图形推理图片） ============
DROP TABLE IF EXISTS t_question;
CREATE TABLE t_question (
    id          BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '主键',
    q_code      VARCHAR(64)     NOT NULL                   COMMENT '题目编号，如 cs-01 / gk-q_fig_1_1_1',
    module      VARCHAR(32)     NOT NULL                   COMMENT '模块：changshi/yanyu/shuliang/panduan/ziliao',
    point       VARCHAR(128)    DEFAULT ''                 COMMENT '考点/章节',
    stem        TEXT            NOT NULL                   COMMENT '题干',
    opt_a       VARCHAR(1024)   DEFAULT ''                 COMMENT '选项 A',
    opt_b       VARCHAR(1024)   DEFAULT ''                 COMMENT '选项 B',
    opt_c       VARCHAR(1024)   DEFAULT ''                 COMMENT '选项 C',
    opt_d       VARCHAR(1024)   DEFAULT ''                 COMMENT '选项 D',
    answer      TINYINT         DEFAULT NULL               COMMENT '正确答案 0=A 1=B 2=C 3=D，图形题可能为 NULL',
    analysis    TEXT            DEFAULT NULL               COMMENT '解析',
    image       VARCHAR(512)    DEFAULT ''                 COMMENT '题目图片相对路径，如 static/graphic/fig/1_1_1.jpg',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_q_code (q_code),
    KEY idx_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库';


-- ============ 2. 用户表（前端刷题/登记） ============
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    u_code      VARCHAR(16)     NOT NULL                   COMMENT '学号',
    name        VARCHAR(32)     NOT NULL                   COMMENT '姓名',
    phone       VARCHAR(16)     NOT NULL                   COMMENT '手机号',
    college     VARCHAR(64)     NOT NULL                   COMMENT '学院',
    major       VARCHAR(64)     NOT NULL                   COMMENT '专业',
    grade       VARCHAR(16)     DEFAULT ''                 COMMENT '年级',
    cls         VARCHAR(32)     DEFAULT ''                 COMMENT '班级',
    first_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    login_count INT             DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uk_u_code (u_code),
    KEY idx_phone (phone),
    KEY idx_college (college)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';


-- ============ 3. 报名/咨询表 ============
DROP TABLE IF EXISTS t_registration;
CREATE TABLE t_registration (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    reg_code        VARCHAR(16)     NOT NULL                   COMMENT '编号 R0001',
    seq             INT             NOT NULL                   COMMENT '流水号',
    name            VARCHAR(32)     NOT NULL                   COMMENT '姓名',
    phone           VARCHAR(16)     NOT NULL                   COMMENT '手机号',
    school_grade    VARCHAR(64)     NOT NULL                   COMMENT '学校年级',
    exam_direction  VARCHAR(64)     NOT NULL                   COMMENT '考试方向',
    class_type      VARCHAR(64)     NOT NULL                   COMMENT '班型',
    contact_time    VARCHAR(64)     DEFAULT '',
    remark          VARCHAR(500)    DEFAULT '',
    status          VARCHAR(16)     DEFAULT '待联系',
    submitted_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_reg_code (reg_code),
    KEY idx_phone (phone),
    KEY idx_status (status),
    KEY idx_submitted (submitted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报名记录';


-- ============ 4. 刷题记录表 ============
DROP TABLE IF EXISTS t_drill_record;
CREATE TABLE t_drill_record (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    user_id         BIGINT          NOT NULL,
    question_id     BIGINT          NOT NULL,
    user_answer     TINYINT         DEFAULT NULL               COMMENT '用户选的 0-3',
    is_correct      TINYINT(1)      NOT NULL DEFAULT 0,
    duration_ms     INT             DEFAULT 0,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='刷题记录';


-- ============ 5. PK 房间表（可持久化历史） ============
DROP TABLE IF EXISTS t_pk_room;
CREATE TABLE t_pk_room (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    room_code       VARCHAR(8)      NOT NULL,
    module          VARCHAR(32)     DEFAULT 'all',
    host_user_id    BIGINT          DEFAULT NULL,
    opponent_user_id BIGINT         DEFAULT NULL,
    host_score      INT             DEFAULT 0,
    opponent_score  INT             DEFAULT 0,
    status          VARCHAR(16)     DEFAULT 'waiting',         -- waiting/playing/ended
    winner_id       BIGINT          DEFAULT NULL,
    started_at      DATETIME        DEFAULT NULL,
    ended_at        DATETIME        DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_room_code (room_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='PK 房间';


-- =====================================================================
-- 初始化数据：管理员账号（密码在 application.yml 里用明文演示）
-- =====================================================================
INSERT INTO t_user (u_code, name, phone, college, major, grade, cls)
    VALUES ('00000000', '管理员', '13800000000', '后台', '管理员', '2024', '-');
