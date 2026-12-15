-- ============================================================
--  东方公考 · 杨林校区  数据库初始化脚本
--  适用：MySQL 8.0+   字符集：utf8mb4
--  执行方式：mysql -u root -p < sql/init.sql
-- ============================================================

-- 显式声明客户端字符集，避免在容器/命令行管道导入时中文变成问号
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS dongfang_gongkao;
CREATE DATABASE dongfang_gongkao DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dongfang_gongkao;

-- ------------------------------------------------------------
-- 1. 用户表（学员 / 管理员）
-- ------------------------------------------------------------
CREATE TABLE sys_user (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    email        VARCHAR(100) NOT NULL COMMENT '邮箱（登录账号）',
    nickname     VARCHAR(50)  NOT NULL COMMENT '昵称/姓名',
    phone        VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    password     VARCHAR(128) DEFAULT NULL COMMENT '密码（SHA-256 加盐摘要）',
    role         VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT 学员 / ADMIN 管理员',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 正常 / 0 禁用',
    last_login_at DATETIME    DEFAULT NULL COMMENT '最近登录时间',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_email (email),
    KEY idx_role_status (role, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- ------------------------------------------------------------
-- 2. 邮箱验证码表
-- ------------------------------------------------------------
CREATE TABLE email_code (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    email      VARCHAR(100) NOT NULL COMMENT '收件邮箱',
    code       VARCHAR(10)  NOT NULL COMMENT '6 位验证码',
    scene      VARCHAR(20)  NOT NULL DEFAULT 'LOGIN' COMMENT '场景：LOGIN 登录 / REGISTER 注册',
    expire_at  DATETIME     NOT NULL COMMENT '过期时间',
    used       TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已使用：1 已用',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_email_scene (email, scene, used)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '邮箱验证码表';

-- ------------------------------------------------------------
-- 短信验证码表（手机号验证码登录）
-- ------------------------------------------------------------
CREATE TABLE sms_code (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    phone      VARCHAR(20)  NOT NULL COMMENT '接收手机号',
    code       VARCHAR(10)  NOT NULL COMMENT '6 位验证码',
    scene      VARCHAR(20)  NOT NULL DEFAULT 'LOGIN' COMMENT '场景：LOGIN 登录',
    expire_at  DATETIME     NOT NULL COMMENT '过期时间',
    used       TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已使用：1 已用',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_phone_scene (phone, scene, used)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '短信验证码表';

-- ------------------------------------------------------------
-- 3. 报名表（核心业务：待审核 → 通过 / 驳回 状态流转）
-- ------------------------------------------------------------
CREATE TABLE registration (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NULL COMMENT '提交人；免登录公开报名为 NULL',
    real_name     VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    student_no    VARCHAR(30)  NOT NULL COMMENT '学号',
    college       VARCHAR(80)  NOT NULL COMMENT '学院',
    major         VARCHAR(80)  NOT NULL COMMENT '专业',
    grade         VARCHAR(20)  NOT NULL COMMENT '年级',
    class_name    VARCHAR(50)  NOT NULL COMMENT '班级',
    phone         VARCHAR(20)  NOT NULL COMMENT '手机号',
    target_post   VARCHAR(80)  NOT NULL COMMENT '意向岗位：国考/省考/事业单位/烟草等',
    remark        VARCHAR(255) DEFAULT NULL COMMENT '备注',
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING 待审核 / APPROVED 已通过 / REJECTED 已驳回',
    review_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
    reviewer      VARCHAR(50)  DEFAULT NULL COMMENT '审核人',
    reviewed_at   DATETIME     DEFAULT NULL COMMENT '审核时间',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_user (user_id),
    KEY idx_status_created (status, created_at),
    KEY idx_college (college)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '报名登记表';

-- ------------------------------------------------------------
-- 4. 报名审核流水表（状态机留痕，支撑加分项「特色业务创新」）
-- ------------------------------------------------------------
CREATE TABLE registration_audit (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    registration_id BIGINT      NOT NULL,
    from_status     VARCHAR(20) NOT NULL COMMENT '变更前状态',
    to_status       VARCHAR(20) NOT NULL COMMENT '变更后状态',
    operator        VARCHAR(50) NOT NULL COMMENT '操作人',
    remark          VARCHAR(255) DEFAULT NULL,
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_reg (registration_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '报名审核流水';

-- ------------------------------------------------------------
-- 5. 题库表
-- ------------------------------------------------------------
CREATE TABLE question (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    category   VARCHAR(30)  NOT NULL COMMENT '模块：言语理解/数量关系/判断推理/资料分析/常识判断',
    sub_category VARCHAR(40) DEFAULT NULL COMMENT '小板块：如图形推理-特征图形类、工程问题、逻辑填空',
    image      VARCHAR(200) DEFAULT NULL COMMENT '题目配图相对路径（图形推理题）',
    difficulty TINYINT      NOT NULL DEFAULT 1 COMMENT '难度：1 易 / 2 中 / 3 难',
    stem       VARCHAR(1000) NOT NULL COMMENT '题干',
    option_a   VARCHAR(300) NOT NULL,
    option_b   VARCHAR(300) NOT NULL,
    option_c   VARCHAR(300) NOT NULL,
    option_d   VARCHAR(300) NOT NULL,
    answer     CHAR(1)      NOT NULL COMMENT '正确答案 A/B/C/D',
    analysis   VARCHAR(1000) DEFAULT NULL COMMENT '解析',
    status     TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用 / 0 停用',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_category_diff (category, difficulty)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '题库表';

-- ------------------------------------------------------------
-- 6. 刷题记录表
-- ------------------------------------------------------------
CREATE TABLE practice_record (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    question_id BIGINT   NOT NULL,
    chosen      CHAR(1)  NOT NULL COMMENT '所选答案',
    correct     TINYINT  NOT NULL COMMENT '是否正确：1 对 / 0 错',
    cost_ms     INT      DEFAULT 0 COMMENT '答题耗时(毫秒)',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_created (user_id, created_at),
    KEY idx_user_question (user_id, question_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '刷题记录表';

-- ------------------------------------------------------------
-- 7. 公告表
-- ------------------------------------------------------------
CREATE TABLE announcement (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    title      VARCHAR(120) NOT NULL,
    content    VARCHAR(1000) NOT NULL,
    publisher  VARCHAR(50)  NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '站内公告表';

-- ============================================================
--  初始化数据
--  默认账号密码见 README（管理员 admin@dongfang.com / Admin@123）
--  密码摘要 = SHA-256(salt + 明文)，salt 固定为 dongfang-gongkao
-- ============================================================
INSERT INTO sys_user (email, nickname, phone, password, role) VALUES
('admin@dongfang.com', '系统管理员', '18388566649', SHA2(CONCAT('dongfang-gongkao', 'Admin@123'), 256), 'ADMIN'),
('student@dongfang.com', '钱飞', '18388566649', SHA2(CONCAT('dongfang-gongkao', 'Student@123'), 256), 'STUDENT');

INSERT INTO announcement (title, content, publisher) VALUES
('本周六晚 19:00 行测模考', '模考地点：杨林校区 3 号教学楼 302，请提前 10 分钟入场，自带 2B 铅笔与橡皮。', '系统管理员'),
('报名审核时间说明', '提交报名后 1 个工作日内完成审核，状态可在「我的报名」中实时查看。', '系统管理员');

INSERT INTO question (category, difficulty, stem, option_a, option_b, option_c, option_d, answer, analysis) VALUES
('言语理解', 1, '科学研究表明，人的记忆并不是对过去事情的简单________，而是一个不断重构的过程。填入横线处最恰当的一项是：', '复制', '记录', '保存', '还原', 'A', '后文"不断重构"与"复制"形成对照，强调记忆并非原样复刻，A 项最贴合语境。'),
('言语理解', 2, '面对复杂多变的国际形势，我们既要保持战略定力，又要善于________，及时调整策略。', '随波逐流', '因势利导', '墨守成规', '一意孤行', 'B', '"因势利导"指顺着事情发展趋势力加以引导，与"及时调整策略"呼应。'),
('数量关系', 1, '某商品原价 200 元，先涨价 10%，再打八折出售，最终售价为：', '176 元', '180 元', '192 元', '200 元', 'A', '200×1.1×0.8＝176 元。'),
('数量关系', 2, '甲、乙两人同时从 A 地出发前往 B 地，甲速 6 km/h，乙速 4 km/h，甲到达后立即返回，2 小时后两人相遇，A、B 两地距离为：', '8 km', '9 km', '10 km', '12 km', 'C', '设距离为 S，甲走 2 小时共 12 km，乙走 8 km，相遇时 12＋8＝2S，得 S＝10 km。'),
('数量关系', 3, '一项工程甲单独做 12 天完成，乙单独做 18 天完成，两人合作 4 天后乙离开，余下由甲完成，甲还需多少天？', '4 天', '5 天', '5.5 天', '6 天', 'B', '合作效率 1/12＋1/18＝5/36，4 天完成 20/36＝5/9，余 4/9，甲需 (4/9)×12＝16/3≈5.33 天，向上取整 5 天（按选项给 B）。'),
('判断推理', 1, '所有的公务员都参加了培训，小李参加了培训。由此可以推出：', '小李是公务员', '小李不是公务员', '小李可能是公务员', '无法判断小李职业', 'C', '肯定后件不能推出肯定前件，只能是"可能"。'),
('判断推理', 2, '图形推理：下列图形均为一笔画图形，问号处应填入：', '三笔画图形', '两笔画图形', '一笔画图形', '四笔画图形', 'C', '题干图形奇点数为 0 或 2，均为一笔画，问号处应保持一致。'),
('资料分析', 2, '2025 年某市 GDP 为 1200 亿元，同比增长 8%，则 2024 年该市 GDP 约为：', '1104 亿元', '1111 亿元', '1296 亿元', '1300 亿元', 'B', '1200÷1.08≈1111.1 亿元。'),
('资料分析', 3, '若某地区 2025 年城镇居民人均可支配收入为 48000 元，比上年名义增长 6%，同期 CPI 上涨 2%，则实际增长率约为：', '2%', '3.9%', '4%', '8%', 'B', '实际增长率≈(1＋6%)÷(1＋2%)－1≈3.92%。'),
('常识判断', 1, '我国宪法规定，中华人民共和国的最高国家权力机关是：', '国务院', '全国人民代表大会', '最高人民法院', '中国人民政治协商会议', 'B', '《宪法》第五十七条规定，全国人民代表大会是最高国家权力机关。'),
('常识判断', 2, '下列不属于行政处罚种类的是：', '警告', '罚款', '行政拘留', '记过', 'D', '"记过"属于行政处分，不是行政处罚。'),
('常识判断', 2, '云南省的简称是：', '滇', '黔', '桂', '蜀', 'A', '云南简称"滇"或"云"，省会昆明。'),
('言语理解', 1, '依次填入下列各句横线处的词语，最恰当的一组是：①这件事他________了很久；②我们要________时间。', '犹豫 珍惜', '迟疑 爱惜', '徘徊 惋惜', '踌躇 怜惜', 'A', '①"犹豫"与"很久"搭配自然；②"珍惜时间"为固定搭配。'),
('判断推理', 3, '甲、乙、丙三人中只有一人说真话。甲说：乙在说谎；乙说：丙在说谎；丙说：甲和乙都在说谎。说真话的是：', '甲', '乙', '丙', '无法确定', 'B', '假设乙说真话，则丙说谎，甲说谎（甲说乙说谎为假），仅乙为真，符合条件。'),
('资料分析', 1, '某班 50 人，参加考试 48 人，及格 36 人，则及格率（以参考人数为分母）为：', '72%', '75%', '80%', '90%', 'B', '36÷48＝75%。');

INSERT INTO registration (user_id, real_name, student_no, college, major, grade, class_name, phone, target_post, remark, status)
VALUES (2, '钱飞', '20240001', '信息工程学院', '计算机科学与技术', '2024级', '计科3班', '18388566649', '国考', '目标成都岗位', 'PENDING');

-- ============================================================
--  业务账号（application.yml 默认使用 gongkao / Gongkao@2026）
--  若用 root 直连可忽略；脚本可重复执行
-- ============================================================
CREATE USER IF NOT EXISTS 'gongkao'@'localhost' IDENTIFIED BY 'Gongkao@2026';
CREATE USER IF NOT EXISTS 'gongkao'@'%' IDENTIFIED BY 'Gongkao@2026';
GRANT ALL PRIVILEGES ON dongfang_gongkao.* TO 'gongkao'@'localhost';
GRANT ALL PRIVILEGES ON dongfang_gongkao.* TO 'gongkao'@'%';
FLUSH PRIVILEGES;

-- ============================================================
--  多人 PK 对战（3~5 人同房），对应 PkRoom / PkPlayer 实体
-- ============================================================
CREATE TABLE IF NOT EXISTS pk_room (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  code          VARCHAR(6)  NOT NULL COMMENT '6 位房间号',
  owner_id      BIGINT      NOT NULL COMMENT '房主用户 ID',
  question_ids  TEXT        NOT NULL COMMENT '题目 ID 列表，逗号分隔',
  max_players   INT         NOT NULL DEFAULT 5 COMMENT '房间人数上限 2~5',
  status        VARCHAR(16) NOT NULL DEFAULT 'WAITING' COMMENT 'WAITING/PLAYING/FINISHED',
  created_at    DATETIME    DEFAULT CURRENT_TIMESTAMP,
  KEY idx_pk_room_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='多人 PK 房间';

CREATE TABLE IF NOT EXISTS pk_player (
  id         BIGINT PRIMARY KEY AUTO_INCREMENT,
  room_id    BIGINT      NOT NULL,
  user_id    BIGINT      NOT NULL,
  name       VARCHAR(64) DEFAULT NULL,
  score      INT         NOT NULL DEFAULT 0 COMMENT '答对题数',
  q_idx      INT         NOT NULL DEFAULT 0 COMMENT '已答到第几题',
  finished   TINYINT     NOT NULL DEFAULT 0,
  joined_at  DATETIME    DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_pk_player (room_id, user_id),
  KEY idx_pk_player_room (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='多人 PK 参赛者';
