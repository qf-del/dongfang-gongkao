-- ============================================================
--  题库小板块（sub_category）自动归类脚本
--  可重复执行：只填充 sub_category 为空的题目
--  执行：mysql dongfang_gongkao < sql/sub_category.sql
-- ============================================================
SET NAMES utf8mb4;

-- 0. 兼容已有库：补字段（新库由 init.sql 直接创建）
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'question' AND COLUMN_NAME = 'sub_category');
SET @ddl := IF(@col = 0,
  'ALTER TABLE question ADD COLUMN sub_category VARCHAR(40) DEFAULT NULL COMMENT ''小板块'' AFTER category',
  'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 1. 判断推理：图形推理按题库十个章节归类
UPDATE question SET sub_category = '规则图形类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第一章%';
UPDATE question SET sub_category = '封闭图形类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第二章%';
UPDATE question SET sub_category = '相同轮廓类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第三章%';
UPDATE question SET sub_category = '黑白元素类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第四章%';
UPDATE question SET sub_category = '特殊元素类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第五章%';
UPDATE question SET sub_category = '相似图形类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第六章%';
UPDATE question SET sub_category = '特征图形类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第七章%';
UPDATE question SET sub_category = '复合考点类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第八章%';
UPDATE question SET sub_category = '修正图形类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第九章%';
UPDATE question SET sub_category = '立体图形类' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '第十章%';

-- 2. 判断推理：文字类小题型
UPDATE question SET sub_category = '类比推理' WHERE category = '判断推理' AND sub_category IS NULL AND stem LIKE '%相当于%';
UPDATE question SET sub_category = '定义判断' WHERE category = '判断推理' AND sub_category IS NULL AND (stem LIKE '%是指%' OR stem LIKE '%属于%的是%');
UPDATE question SET sub_category = '逻辑判断' WHERE category = '判断推理' AND sub_category IS NULL;

-- 3. 数量关系
UPDATE question SET sub_category = '工程问题'   WHERE category = '数量关系' AND sub_category IS NULL AND stem LIKE '%工程%';
UPDATE question SET sub_category = '行程问题'   WHERE category = '数量关系' AND sub_category IS NULL AND (stem LIKE '%相距%' OR stem LIKE '%相向%');
UPDATE question SET sub_category = '经济利润'   WHERE category = '数量关系' AND sub_category IS NULL AND (stem LIKE '%成本%' OR stem LIKE '%利润%' OR stem LIKE '%标价%');
UPDATE question SET sub_category = '浓度问题'   WHERE category = '数量关系' AND sub_category IS NULL AND (stem LIKE '%浓度%' OR stem LIKE '%盐水%');
UPDATE question SET sub_category = '排列组合'   WHERE category = '数量关系' AND sub_category IS NULL AND (stem LIKE '%排成%' OR stem LIKE '%多少种%');
UPDATE question SET sub_category = '年龄问题'   WHERE category = '数量关系' AND sub_category IS NULL AND stem LIKE '%年龄%';
UPDATE question SET sub_category = '数字推理'   WHERE category = '数量关系' AND sub_category IS NULL AND stem LIKE '%数列%';
UPDATE question SET sub_category = '植树问题'   WHERE category = '数量关系' AND sub_category IS NULL AND (stem LIKE '%种树%' OR stem LIKE '%每隔%');
UPDATE question SET sub_category = '概率问题'   WHERE category = '数量关系' AND sub_category IS NULL AND stem LIKE '%概率%';
UPDATE question SET sub_category = '几何问题'   WHERE category = '数量关系' AND sub_category IS NULL AND (stem LIKE '%长方形%' OR stem LIKE '%面积%');
UPDATE question SET sub_category = '计算问题'   WHERE category = '数量关系' AND sub_category IS NULL;

-- 4. 言语理解
UPDATE question SET sub_category = '语句表达'   WHERE category = '言语理解' AND sub_category IS NULL AND (stem LIKE '%①②%' OR stem LIKE '%排序%');
UPDATE question SET sub_category = '逻辑填空'   WHERE category = '言语理解' AND sub_category IS NULL AND (stem LIKE '%＿＿%' OR stem LIKE '%成语%');
UPDATE question SET sub_category = '片段阅读'   WHERE category = '言语理解' AND sub_category IS NULL;

-- 5. 常识判断
UPDATE question SET sub_category = '法律常识'   WHERE category = '常识判断' AND sub_category IS NULL AND (stem LIKE '%宪法%' OR stem LIKE '%刑法%' OR stem LIKE '%行政处罚%' OR stem LIKE '%犯罪%');
UPDATE question SET sub_category = '政治理论'   WHERE category = '常识判断' AND sub_category IS NULL AND (stem LIKE '%政治制度%' OR stem LIKE '%二十大%' OR stem LIKE '%国家机构%' OR stem LIKE '%人民代表大会%');
UPDATE question SET sub_category = '经济常识'   WHERE category = '常识判断' AND sub_category IS NULL AND (stem LIKE '%货币%' OR stem LIKE '%经济制度%');
UPDATE question SET sub_category = '科技生活'   WHERE category = '常识判断' AND sub_category IS NULL AND (stem LIKE '%新能源%' OR stem LIKE '%高压锅%' OR stem LIKE '%地震%' OR stem LIKE '%节气%');
UPDATE question SET sub_category = '人文历史'   WHERE category = '常识判断' AND sub_category IS NULL AND (stem LIKE '%出自%' OR stem LIKE '%著作%' OR stem LIKE '%诗%');
UPDATE question SET sub_category = '地理省情'   WHERE category = '常识判断' AND sub_category IS NULL AND (stem LIKE '%云南%' OR stem LIKE '%简称%');
UPDATE question SET sub_category = '综合常识'   WHERE category = '常识判断' AND sub_category IS NULL;

-- 6. 资料分析
UPDATE question SET sub_category = '比重问题'   WHERE category = '资料分析' AND sub_category IS NULL AND (stem LIKE '%比重%' OR stem LIKE '%占比%');
UPDATE question SET sub_category = '平均数问题' WHERE category = '资料分析' AND sub_category IS NULL AND (stem LIKE '%人均%' OR stem LIKE '%平均%');
UPDATE question SET sub_category = '增长问题'   WHERE category = '资料分析' AND sub_category IS NULL AND (stem LIKE '%增长%' OR stem LIKE '%增加%' OR stem LIKE '%增速%');
UPDATE question SET sub_category = '综合分析'   WHERE category = '资料分析' AND sub_category IS NULL;

-- 7. 兜底
UPDATE question SET sub_category = '综合练习' WHERE sub_category IS NULL OR sub_category = '';
