-- ============================================================
-- 数据字典统一设计脚本（检查项目 / 时间段）
-- 说明：
-- 1. 采用 sys_dict_group + sys_dict_item 两张表统一管理所有字典
-- 2. 通过 group_code 区分不同字典分类
-- 3. 删掉旧版脚本创建的表，避免重复执行导致冲突
-- ============================================================

DROP TABLE IF EXISTS `sys_dict_item`;
DROP TABLE IF EXISTS `sys_dict_group`;

CREATE TABLE `sys_dict_group` (
                                  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典分组ID',
                                  `group_code` varchar(64) NOT NULL COMMENT '分组编码',
                                  `group_name` varchar(100) NOT NULL COMMENT '分组名称',
                                  `group_type` varchar(32) NOT NULL DEFAULT 'custom' COMMENT '类型：system/custom',
                                  `remark` varchar(255) DEFAULT NULL COMMENT '说明',
                                  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
                                  `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序号',
                                  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  UNIQUE KEY `uk_sys_dict_group_code` (`group_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据字典分组';

CREATE TABLE `sys_dict_item` (
                                 `id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典项ID',
                                 `group_code` varchar(64) NOT NULL COMMENT '所属分组编码',
                                 `item_code` varchar(64) NOT NULL COMMENT '字典项编码',
                                 `item_name` varchar(100) NOT NULL COMMENT '字典项名称',
                                 `item_value` varchar(255) DEFAULT NULL COMMENT '实际值或显示值',
                                 `item_type` varchar(32) NOT NULL DEFAULT 'string' COMMENT '值类型：string/int/boolean/json',
                                 `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
                                 `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序号',
                                 `remark` varchar(255) DEFAULT NULL COMMENT '说明',
                                 `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                 PRIMARY KEY (`id`),
                                 UNIQUE KEY `uk_sys_dict_item_group_code` (`group_code`, `item_code`),
                                 KEY `idx_sys_dict_item_group_status` (`group_code`, `status`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据字典项';

-- 1. 检查项目分组
INSERT INTO `sys_dict_group` (`group_code`, `group_name`, `group_type`, `remark`, `status`, `sort_no`)
VALUES
    ('exam_project', '检查项目', 'system', '体检套餐中的检查项目配置', 1, 1),
    ('exam_time_slot', '时间段', 'system', '体检预约的时间段配置', 1, 2);

-- 2. 检查项目字典项
INSERT INTO `sys_dict_item`
(`group_code`, `item_code`, `item_name`, `item_value`, `item_type`, `status`, `sort_no`, `remark`)
VALUES
    ('exam_project', 'blood_test', '血常规', 'blood_test', 'string', 1, 1, '常规血液检测项目'),
    ('exam_project', 'urine_test', '尿常规', 'urine_test', 'string', 1, 2, '常规尿液检测项目'),
    ('exam_project', 'blood_pressure', '血压检测', 'blood_pressure', 'string', 1, 3, '血压及心血管风险筛查'),
    ('exam_project', 'blood_glucose', '血糖检测', 'blood_glucose', 'string', 1, 4, '糖代谢筛查项目'),
    ('exam_project', 'ecg', '心电图', 'ecg', 'string', 1, 5, '心电图检查项目'),
    ('exam_project', 'liver_function', '肝功能', 'liver_function', 'string', 1, 6, '肝功能检测项目'),
    ('exam_project', 'kidney_function', '肾功能', 'kidney_function', 'string', 1, 7, '肾功能检测项目'),
    ('exam_project', 'vision_check', '视力检查', 'vision_check', 'string', 1, 8, '视力与眼部健康检查');

-- 3. 时间段字典项
INSERT INTO `sys_dict_item`
(`group_code`, `item_code`, `item_name`, `item_value`, `item_type`, `status`, `sort_no`, `remark`)
VALUES
    ('exam_time_slot', 'morning', '上午', '08:00-11:30', 'string', 1, 1, '上午体检时间段'),
    ('exam_time_slot', 'afternoon', '下午', '13:30-17:00', 'string', 1, 2, '下午体检时间段'),
    ('exam_time_slot', 'evening', '晚上', '18:00-20:00', 'string', 1, 3, '晚上体检时间段');

-- 说明：
-- 1. group_code 可理解为“字典类型”，例如 exam_project、exam_time_slot
-- 2. item_code 是分组内唯一键，用于前端下拉、复选框、回显
-- 3. item_value 可保存实际内容，如时间段范围，便于后端组装 JSON