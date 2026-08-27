-- ============================================================
-- 数据字典统一表脚本（单表方案）
-- 说明：
-- 1. 这是最终推荐方案：只保留一张 sys_dict 表
-- 2. 通过 dict_type 区分类型，如 exam_project、exam_time_slot
-- 3. 通过 dict_code 作为该类型下唯一编码
-- 4. 删除旧版数据字典表，避免重复执行冲突
-- ============================================================

DROP TABLE IF EXISTS `sys_dict_item`;
DROP TABLE IF EXISTS `sys_dict_group`;
DROP TABLE IF EXISTS `sys_dict`;

CREATE TABLE `sys_dict` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典ID',
  `dict_type` varchar(64) NOT NULL COMMENT '字典类型，例如 exam_project / exam_time_slot',
  `dict_code` varchar(64) NOT NULL COMMENT '字典编码，例如 blood_test / morning',
  `dict_name` varchar(100) NOT NULL COMMENT '字典名称，例如 血常规 / 上午',
  `dict_value` varchar(255) DEFAULT NULL COMMENT '字典值，例如 blood_test / 08:00-11:30',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序号',
  `remark` varchar(255) DEFAULT NULL COMMENT '说明',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_dict_type_code` (`dict_type`, `dict_code`),
  KEY `idx_sys_dict_type_status` (`dict_type`, `status`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='统一数据字典表';

-- 检查项目字典
INSERT INTO `sys_dict` (`dict_type`, `dict_code`, `dict_name`, `dict_value`, `status`, `sort_no`, `remark`)
VALUES
  ('exam_project', 'blood_test', '血常规', 'blood_test', 1, 1, '常规血液检测项目'),
  ('exam_project', 'urine_test', '尿常规', 'urine_test', 1, 2, '常规尿液检测项目'),
  ('exam_project', 'blood_pressure', '血压检测', 'blood_pressure', 1, 3, '血压及心血管风险筛查'),
  ('exam_project', 'blood_glucose', '血糖检测', 'blood_glucose', 1, 4, '糖代谢筛查项目'),
  ('exam_project', 'ecg', '心电图', 'ecg', 1, 5, '心电图检查项目'),
  ('exam_project', 'liver_function', '肝功能', 'liver_function', 1, 6, '肝功能检测项目'),
  ('exam_project', 'kidney_function', '肾功能', 'kidney_function', 1, 7, '肾功能检测项目'),
  ('exam_project', 'vision_check', '视力检查', 'vision_check', 1, 8, '视力与眼部健康检查');

-- 时间段字典
INSERT INTO `sys_dict` (`dict_type`, `dict_code`, `dict_name`, `dict_value`, `status`, `sort_no`, `remark`)
VALUES
  ('exam_time_slot', 'morning', '上午', '08:00-11:30', 1, 1, '上午体检时间段'),
  ('exam_time_slot', 'afternoon', '下午', '13:30-17:00', 1, 2, '下午体检时间段'),
  ('exam_time_slot', 'evening', '晚上', '18:00-20:00', 1, 3, '晚上体检时间段');

-- 说明：
-- 1. dict_type 统一用于区分不同字典类别
-- 2. dict_code 用于唯一标识该类字典项
-- 3. dict_name 是显示名称，适合前端下拉框展示
-- 4. dict_value 可用于保存值、时间范围或实际业务值
-- 5. 该方案可持续扩展，不用新增表
