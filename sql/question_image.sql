-- ============================================================
--  图形推理题配图（question.image）
--  旧站题库的图形题只有题干编号，图案在 static/graphic/fig/*.jpg
--  本脚本可重复执行：补字段 + 按「案例 X.Y.Z」回填图片路径
-- ============================================================
SET NAMES utf8mb4;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'question' AND COLUMN_NAME = 'image');
SET @ddl := IF(@col = 0,
  'ALTER TABLE question ADD COLUMN image VARCHAR(200) DEFAULT NULL COMMENT ''题目配图相对路径'' AFTER sub_category',
  'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 图形推理章节题：题干形如「第七章 特征图形类 · 案例 42.1.1」，对应 42_1_1.jpg
UPDATE question
SET image = CONCAT('/static/graphic/fig/', REPLACE(SUBSTRING_INDEX(stem, '案例 ', -1), '.', '_'), '.jpg')
WHERE category = '判断推理'
  AND stem LIKE '%· 案例%'
  AND stem REGEXP '案例 [0-9]+\\.[0-9]+\\.[0-9]+';

-- 图形题本身没有文字选项（选项就在图里），前端按「图 A/图 B/图 C/图 D」渲染四个可点按钮
