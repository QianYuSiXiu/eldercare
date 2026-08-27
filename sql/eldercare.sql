/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80041 (8.0.41)
 Source Host           : localhost:3306
 Source Schema         : eldercare

 Target Server Type    : MySQL
 Target Server Version : 80041 (8.0.41)
 File Encoding         : 65001

 Date: 27/08/2026 09:18:59
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for activity_registration
-- ----------------------------
DROP TABLE IF EXISTS `activity_registration`;
CREATE TABLE `activity_registration`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `activity_id` bigint NOT NULL COMMENT '活动 ID',
  `check_in_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '未签到' COMMENT '签到状态：未签到/已签到',
  `check_in_time` datetime NULL DEFAULT NULL COMMENT '签到时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_activity`(`user_id` ASC, `activity_id` ASC) USING BTREE,
  INDEX `idx_activity_id`(`activity_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 24 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '活动报名表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of activity_registration
-- ----------------------------
INSERT INTO `activity_registration` VALUES (2, 3, 1, '已签到', '2026-09-01 08:58:00', '2026-08-21 09:15:00', '2026-09-01 08:58:00', 0);
INSERT INTO `activity_registration` VALUES (3, 4, 1, '未签到', NULL, '2026-08-22 14:20:00', '2026-08-22 14:20:00', 0);
INSERT INTO `activity_registration` VALUES (5, 5, 2, '未签到', NULL, '2026-08-26 16:45:00', '2026-08-26 16:45:00', 0);
INSERT INTO `activity_registration` VALUES (8, 8, 6, '未签到', NULL, '2026-08-28 09:00:00', '2026-08-28 09:00:00', 0);
INSERT INTO `activity_registration` VALUES (9, 3, 6, '未签到', NULL, '2026-08-29 10:30:00', '2026-08-29 10:30:00', 0);
INSERT INTO `activity_registration` VALUES (10, 4, 5, '已签到', '2026-04-10 08:30:00', '2026-04-05 14:00:00', '2026-04-10 08:30:00', 0);
INSERT INTO `activity_registration` VALUES (23, 2, 2, '未签到', NULL, '2026-08-24 11:21:41', '2026-08-24 11:21:41', 0);

-- ----------------------------
-- Table structure for ai_conversation_message
-- ----------------------------
DROP TABLE IF EXISTS `ai_conversation_message`;
CREATE TABLE `ai_conversation_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息 ID',
  `session_id` bigint NOT NULL COMMENT '会话 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色：USER/ASSISTANT',
  `message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id` ASC) USING BTREE,
  INDEX `idx_user_session`(`user_id` ASC, `session_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI 对话消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_conversation_message
-- ----------------------------
INSERT INTO `ai_conversation_message` VALUES (1, 1, 2, 'USER', '我最近血压有点高，应该注意什么？', '2026-08-20 09:15:00', '2026-08-20 09:15:00', 0);
INSERT INTO `ai_conversation_message` VALUES (2, 1, 2, 'ASSISTANT', '您好！血压偏高需要从以下几个方面注意：1.饮食方面，减少盐分摄入，每日不超过5克，多吃蔬菜水果；2.运动方面，建议每周进行3-5次中等强度有氧运动，如快走、太极拳；3.作息方面，保证充足睡眠，避免熬夜；4.定期监测血压，建议每天早晚各测一次。如果血压持续偏高，建议及时就医。', '2026-08-20 09:15:05', '2026-08-20 09:15:05', 0);
INSERT INTO `ai_conversation_message` VALUES (3, 1, 2, 'USER', '那我可以吃什么水果比较好？', '2026-08-20 09:16:00', '2026-08-20 09:16:00', 0);
INSERT INTO `ai_conversation_message` VALUES (4, 1, 2, 'ASSISTANT', '适合高血压患者的水果有：香蕉（富含钾元素，有助于排钠降压）、苹果（含有果胶和钾，对心血管有益）、橙子（富含维生素C和钾）、猕猴桃（富含镁元素，有助于扩张血管）、山楂（有辅助降血脂作用）。建议每天食用200-350克水果，注意如果同时有糖尿病，需要选择低糖水果并控制量。', '2026-08-20 09:16:08', '2026-08-20 09:16:08', 0);
INSERT INTO `ai_conversation_message` VALUES (5, 2, 3, 'USER', '老年人每天睡几个小时比较合适？', '2026-08-21 14:20:00', '2026-08-21 14:20:00', 0);
INSERT INTO `ai_conversation_message` VALUES (6, 2, 3, 'ASSISTANT', '老年人的睡眠需求与年轻人有所不同。一般来说，65岁以上老年人每天建议睡眠7-8小时，但实际上很多老年人睡眠会变浅、容易早醒，这是正常的生理变化。建议：1.保持规律作息，每天同一时间上床和起床；2.白天适当活动，避免长时间午睡（不超过30分钟）；3.睡前避免喝咖啡、浓茶，可用温水泡脚；4.如果长期失眠，建议就医排查原因。', '2026-08-21 14:20:10', '2026-08-21 14:20:10', 0);
INSERT INTO `ai_conversation_message` VALUES (7, 3, 4, 'USER', '糖尿病患者饮食需要注意什么？', '2026-08-19 10:00:00', '2026-08-19 10:00:00', 0);
INSERT INTO `ai_conversation_message` VALUES (8, 3, 4, 'ASSISTANT', '糖尿病患者的饮食管理非常重要，核心原则是控制总热量、均衡营养、定时定量。具体建议：1.主食选择低GI食物，如糙米、燕麦、全麦面包，减少精米白面；2.多吃蔬菜，尤其是绿叶蔬菜，每日不少于500克；3.蛋白质选择优质蛋白，如鱼、禽、蛋、豆制品；4.水果选择低糖种类，如柚子、草莓、苹果，在两餐之间食用；5.严格限制含糖饮料和甜食；6.少食多餐，避免暴饮暴食。建议定期监测血糖，根据血糖情况调整饮食。', '2026-08-19 10:00:12', '2026-08-19 10:00:12', 0);
INSERT INTO `ai_conversation_message` VALUES (9, 4, 5, 'USER', '膝盖疼可以做什么运动？', '2026-08-22 16:30:00', '2026-08-22 16:30:00', 0);
INSERT INTO `ai_conversation_message` VALUES (10, 4, 5, 'ASSISTANT', '膝盖疼痛时选择运动要特别谨慎，应避免对膝关节冲击大的运动。推荐的运动有：1.游泳，特别是自由泳和仰泳，水的浮力可减轻关节负担；2.骑自行车，调整好座椅高度，避免过度屈膝；3.平地散步，选择平整路面，穿舒适的运动鞋；4.直腿抬高训练，可增强大腿肌肉力量，保护膝关节；5.太极拳，动作舒缓，对关节友好。应避免：爬山、爬楼梯、深蹲、跑步、跳跃等运动。如果疼痛明显，建议先就医检查。', '2026-08-22 16:30:15', '2026-08-22 16:30:15', 0);
INSERT INTO `ai_conversation_message` VALUES (11, 5, 6, 'USER', '如何预防骨质疏松？', '2026-08-18 11:00:00', '2026-08-18 11:00:00', 0);
INSERT INTO `ai_conversation_message` VALUES (12, 5, 6, 'ASSISTANT', '骨质疏松是老年人常见问题，预防比治疗更重要。建议从以下方面入手：1.补充钙质，每日钙摄入量建议1000-1200mg，可通过牛奶、豆制品、深绿色蔬菜获取，必要时服用钙剂；2.补充维生素D，促进钙吸收，每天晒太阳15-20分钟；3.适度运动，尤其是负重运动和抗阻训练，如快走、哑铃操；4.避免吸烟和过量饮酒；5.防止跌倒，家中做好防滑措施；6.定期做骨密度检查，尤其是绝经后女性和65岁以上男性。', '2026-08-18 11:00:10', '2026-08-18 11:00:10', 0);
INSERT INTO `ai_conversation_message` VALUES (13, 5, 6, 'USER', '钙片什么时候吃吸收最好？', '2026-08-18 11:01:00', '2026-08-18 11:01:00', 0);
INSERT INTO `ai_conversation_message` VALUES (14, 5, 6, 'ASSISTANT', '钙片的服用时间确实会影响吸收效果。最佳服用时间是：1.晚餐后或睡前服用，因为夜间血钙浓度较低，此时补钙吸收更好；2.如果每日剂量较大，建议分成两次服用，早晚各一次，避免一次服用过多导致吸收下降；3.避免与菠菜、苋菜等富含草酸的食物同时服用，以免形成草酸钙影响吸收；4.不要与铁剂同时服用，两者会互相影响吸收，间隔至少2小时。另外，补钙的同时一定要配合维生素D和适度运动，才能达到最佳效果。', '2026-08-18 11:01:08', '2026-08-18 11:01:08', 0);
INSERT INTO `ai_conversation_message` VALUES (15, 1, 2, 'USER', '好的，谢谢医生！', '2026-08-20 09:17:00', '2026-08-20 09:17:00', 0);

-- ----------------------------
-- Table structure for ai_conversation_session
-- ----------------------------
DROP TABLE IF EXISTS `ai_conversation_session`;
CREATE TABLE `ai_conversation_session`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `session_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '会话名称',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI 会话表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_conversation_session
-- ----------------------------
INSERT INTO `ai_conversation_session` VALUES (1, 2, '血压高日常注意事项', '2026-08-20 09:15:00', '2026-08-20 09:17:00', 0);
INSERT INTO `ai_conversation_session` VALUES (2, 3, '老年人睡眠健康咨询', '2026-08-21 14:20:00', '2026-08-21 14:20:10', 0);
INSERT INTO `ai_conversation_session` VALUES (3, 4, '糖尿病饮食管理', '2026-08-19 10:00:00', '2026-08-19 10:00:12', 0);
INSERT INTO `ai_conversation_session` VALUES (4, 5, '膝盖疼痛运动建议', '2026-08-22 16:30:00', '2026-08-22 16:30:15', 0);
INSERT INTO `ai_conversation_session` VALUES (5, 6, '骨质疏松预防指南', '2026-08-18 11:00:00', '2026-08-18 11:01:08', 0);

-- ----------------------------
-- Table structure for appointment
-- ----------------------------
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '预约 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `slot_id` bigint NOT NULL COMMENT '时段 ID',
  `package_id` bigint NOT NULL COMMENT '套餐 ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '待确认' COMMENT '状态：待确认/已确认/已取消/已完成',
  `report_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '体检报告文件相对路径',
  `original_filename` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '体检报告原始文件名',
  `report_upload_time` datetime NULL DEFAULT NULL COMMENT '报告上传时间',
  `upload_admin_id` bigint NULL DEFAULT NULL COMMENT '上传管理员 ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_slot_id`(`slot_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '体检预约表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of appointment
-- ----------------------------
INSERT INTO `appointment` VALUES (2, 3, 2, 2, '已完成', '/reports/2026/08/lixiuying_report.pdf', '李秀英_心脑专项体检报告_20260826.pdf', '2026-08-27 14:30:00', 1, '2026-08-21 09:30:00', '2026-08-27 14:30:00', 0);
INSERT INTO `appointment` VALUES (3, 4, 3, 1, '已确认', NULL, NULL, NULL, NULL, '2026-08-25 14:00:00', '2026-08-25 14:00:00', 0);
INSERT INTO `appointment` VALUES (4, 5, 4, 3, '已确认', NULL, NULL, NULL, NULL, '2026-08-26 11:00:00', '2026-08-26 11:00:00', 0);
INSERT INTO `appointment` VALUES (5, 6, 5, 2, '待确认', NULL, NULL, NULL, NULL, '2026-08-28 16:00:00', '2026-08-28 16:00:00', 0);
INSERT INTO `appointment` VALUES (6, 7, 6, 1, '已取消', NULL, NULL, NULL, NULL, '2026-08-15 10:00:00', '2026-08-16 09:00:00', 0);
INSERT INTO `appointment` VALUES (7, 8, 7, 2, '已完成', '/reports/2026/07/zhaozhiming_report.pdf', '赵志明_心脑专项体检报告_20260720.pdf', '2026-07-21 11:00:00', 1, '2026-07-15 09:00:00', '2026-07-21 11:00:00', 0);
INSERT INTO `appointment` VALUES (11, 2, 1, 1, '已取消', NULL, NULL, NULL, NULL, '2026-08-24 09:33:21', '2026-08-24 10:09:05', 0);
INSERT INTO `appointment` VALUES (13, 2, 1, 1, '已完成', 'report/202608/219326302dd04ad09e7ed32e1dddfb24.pdf', '个人简历.pdf', '2026-08-25 16:54:53', 1, '2026-08-24 11:03:16', '2026-08-25 16:54:52', 0);

-- ----------------------------
-- Table structure for appointment_package
-- ----------------------------
DROP TABLE IF EXISTS `appointment_package`;
CREATE TABLE `appointment_package`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '套餐 ID',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '套餐名称',
  `cover_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图 URL',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '套餐描述',
  `price` int NULL DEFAULT 0 COMMENT '所需积分',
  `suitable_people` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '适合人群',
  `items` json NULL COMMENT '包含项目列表 JSON',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '启用' COMMENT '状态：启用/禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '体检套餐表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of appointment_package
-- ----------------------------
INSERT INTO `appointment_package` VALUES (1, '基础体检套餐', NULL, '适合健康人群的基础体检，包含常规血常规、心电图等检查', 500, '所有人群', '[\"血常规\", \"尿常规\", \"肝功能\", \"肾功能\", \"心电图\", \"胸部 X 光\"]', '启用', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `appointment_package` VALUES (2, '中老年心脑专项套餐', NULL, '针对中老年人深度排查心脑血管健康', 1000, '45 岁以上人群', '[\"基础套餐全部项目\", \"肿瘤标志物\", \"颈动脉彩超\", \"骨密度检测\", \"甲状腺功能\"]', '启用', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `appointment_package` VALUES (3, '女性专属关爱套餐', NULL, '针对女性健康特点设计的深度筛查', 800, '女性人群', '[\"基础套餐全部项目\", \"妇科检查\", \"乳腺彩超\", \"HPV 检测\", \"TCT 检查\"]', '启用', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `appointment_package` VALUES (4, '老年高血压专项筛查套餐', 'https://example.com/cover.jpg', '针对心血管指标的深度体检', NULL, '50岁以上中老年人', '[\"动态血压\", \"颈动脉彩超\", \"心电图\"]', '启用', '2026-08-25 16:47:46', '2026-08-25 16:47:46', 0);

-- ----------------------------
-- Table structure for appointment_slot
-- ----------------------------
DROP TABLE IF EXISTS `appointment_slot`;
CREATE TABLE `appointment_slot`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '时段 ID',
  `package_id` bigint NOT NULL COMMENT '套餐 ID',
  `appoint_date` date NOT NULL COMMENT '预约日期',
  `time_range` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '时间段，如 09:00-10:00',
  `max_count` int NULL DEFAULT 10 COMMENT '最大预约人数',
  `current_count` int NULL DEFAULT 0 COMMENT '当前已预约人数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '可预约' COMMENT '状态：可预约/已满/已关闭',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_package_date`(`package_id` ASC, `appoint_date` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '预约时段表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of appointment_slot
-- ----------------------------
INSERT INTO `appointment_slot` VALUES (1, 1, '2026-08-25', '08:00-09:00', 10, 4, '可预约', '2026-08-18 14:00:00', '2026-08-24 11:03:16', 0);
INSERT INTO `appointment_slot` VALUES (2, 2, '2026-08-26', '08:00-09:00', 8, 2, '可预约', '2026-08-18 14:00:00', '2026-08-26 09:00:00', 0);
INSERT INTO `appointment_slot` VALUES (3, 1, '2026-09-01', '08:00-09:00', 10, 1, '可预约', '2026-08-20 10:00:00', '2026-08-25 14:00:00', 0);
INSERT INTO `appointment_slot` VALUES (4, 3, '2026-09-02', '08:30-09:30', 8, 1, '可预约', '2026-08-20 10:00:00', '2026-08-26 11:00:00', 0);
INSERT INTO `appointment_slot` VALUES (5, 2, '2026-09-03', '09:00-10:00', 8, 1, '可预约', '2026-08-20 10:00:00', '2026-08-28 16:00:00', 0);
INSERT INTO `appointment_slot` VALUES (6, 1, '2026-08-20', '08:00-09:00', 10, 0, '已关闭', '2026-08-10 09:00:00', '2026-08-20 09:00:00', 0);
INSERT INTO `appointment_slot` VALUES (7, 2, '2026-07-20', '08:00-09:00', 8, 5, '已关闭', '2026-07-10 09:00:00', '2026-07-20 09:00:00', 0);
INSERT INTO `appointment_slot` VALUES (8, 2, '2026-09-05', '08:00-09:00', 8, 1, '可预约', '2026-08-22 10:00:00', '2026-08-28 10:30:00', 0);
INSERT INTO `appointment_slot` VALUES (9, 1, '2026-09-08', '09:00-10:00', 10, 0, '可预约', '2026-08-25 10:00:00', '2026-08-22 13:59:18', 0);
INSERT INTO `appointment_slot` VALUES (10, 3, '2026-09-10', '08:30-09:30', 8, 0, '可预约', '2026-08-25 10:00:00', '2026-08-25 10:00:00', 0);
INSERT INTO `appointment_slot` VALUES (11, 2, '2026-09-12', '10:00-11:00', 8, 0, '可预约', '2026-08-26 10:00:00', '2026-08-26 10:00:00', 0);
INSERT INTO `appointment_slot` VALUES (12, 1, '2026-09-15', '08:00-09:00', 10, 0, '可预约', '2026-08-27 10:00:00', '2026-08-27 10:00:00', 0);
INSERT INTO `appointment_slot` VALUES (13, 1, '2026-08-30', '08:00-09:00', 10, 0, '可预约', '2026-08-25 16:48:31', '2026-08-25 16:48:31', 0);
INSERT INTO `appointment_slot` VALUES (14, 1, '2026-08-30', '09:00-10:00', 10, 0, '可预约', '2026-08-25 16:48:31', '2026-08-25 16:48:31', 0);
INSERT INTO `appointment_slot` VALUES (15, 1, '2026-08-30', '10:00-11:00', 10, 0, '可预约', '2026-08-25 16:48:31', '2026-08-25 16:48:31', 0);

-- ----------------------------
-- Table structure for assessment_result
-- ----------------------------
DROP TABLE IF EXISTS `assessment_result`;
CREATE TABLE `assessment_result`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评测结果 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `questionnaire_id` bigint NOT NULL COMMENT '问卷 ID',
  `answers` json NULL COMMENT '答案快照 JSON',
  `rule_score` int NULL DEFAULT NULL COMMENT '规则分（百分制）',
  `ai_score` int NULL DEFAULT NULL COMMENT 'AI 评分（百分制）',
  `ai_suggestion` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'AI 建议',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_questionnaire_id`(`questionnaire_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评测结果表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of assessment_result
-- ----------------------------
INSERT INTO `assessment_result` VALUES (1, 2, 1, '[{\"answer\": \"60岁以上\", \"questionId\": 1}, {\"score\": 6, \"answer\": \"一般，偶尔失眠\", \"questionId\": 2}, {\"score\": 4, \"answer\": \"1-2 次\", \"questionId\": 3}, {\"answer\": \"最近偶尔头晕，血压偏高\", \"questionId\": 4}]', 50, 65, '您的整体健康状况一般，存在血压偏高和运动量不足的问题。建议：1.增加运动量，每周至少3-4次中等强度运动，如快走、太极拳；2.注意监测血压，如持续偏高建议就医；3.改善睡眠质量，保持规律作息；4.饮食清淡，减少盐分摄入。', '2026-08-19 10:00:00', '2026-08-19 10:00:00', 0);
INSERT INTO `assessment_result` VALUES (2, 3, 1, '[{\"answer\": \"60岁以上\", \"questionId\": 1}, {\"score\": 10, \"answer\": \"很好，每天睡 7-8 小时\", \"questionId\": 2}, {\"score\": 8, \"answer\": \"3-4 次\", \"questionId\": 3}, {\"answer\": \"身体状况良好，无明显不适\", \"questionId\": 4}]', 90, 88, '您的整体健康状况优秀！睡眠充足、运动规律，继续保持当前的生活方式。建议定期体检，关注骨密度和心脑血管健康。', '2026-08-20 14:30:00', '2026-08-20 14:30:00', 0);
INSERT INTO `assessment_result` VALUES (3, 4, 1, '[{\"answer\": \"60岁以上\", \"questionId\": 1}, {\"score\": 3, \"answer\": \"较差，经常失眠\", \"questionId\": 2}, {\"score\": 1, \"answer\": \"几乎不运动\", \"questionId\": 3}, {\"answer\": \"有糖尿病史，血糖控制一般\", \"questionId\": 4}]', 20, 35, '您的健康风险偏高，需要重点关注：1.糖尿病管理，严格控制饮食，定期监测血糖；2.改善睡眠，建议就医排查失眠原因；3.循序渐进增加运动，从散步开始；4.建议尽快预约全面体检，了解身体整体状况。', '2026-08-18 09:00:00', '2026-08-18 09:00:00', 0);
INSERT INTO `assessment_result` VALUES (4, 5, 1, '[{\"answer\": \"46-60岁\", \"questionId\": 1}, {\"score\": 6, \"answer\": \"一般，偶尔失眠\", \"questionId\": 2}, {\"score\": 8, \"answer\": \"3-4 次\", \"questionId\": 3}, {\"answer\": \"膝盖偶尔疼痛，其他正常\", \"questionId\": 4}]', 70, 75, '您的健康状况良好，运动量适中。需要注意：1.膝关节保护，避免爬山、爬楼梯等对膝盖负担大的运动；2.可选择游泳、骑自行车等对关节友好的运动；3.注意补钙，预防骨质疏松；4.保持规律作息。', '2026-08-21 16:00:00', '2026-08-21 16:00:00', 0);
INSERT INTO `assessment_result` VALUES (5, 6, 1, '[{\"answer\": \"60岁以上\", \"questionId\": 1}, {\"score\": 10, \"answer\": \"很好，每天睡 7-8 小时\", \"questionId\": 2}, {\"score\": 10, \"answer\": \"5 次以上\", \"questionId\": 3}, {\"answer\": \"身体很好，每天坚持锻炼\", \"questionId\": 4}]', 100, 95, '非常棒！您的健康状况优秀，生活习惯非常健康。坚持运动和规律作息是保持健康的关键。建议继续保持，定期体检，关注身体变化。', '2026-08-17 11:00:00', '2026-08-17 11:00:00', 0);
INSERT INTO `assessment_result` VALUES (6, 7, 1, '[{\"answer\": \"60岁以上\", \"questionId\": 1}, {\"score\": 1, \"answer\": \"非常差，严重影响生活\", \"questionId\": 2}, {\"score\": 4, \"answer\": \"1-2 次\", \"questionId\": 3}, {\"answer\": \"长期失眠，情绪低落\", \"questionId\": 4}]', 25, 30, '您的健康状况需要重点关注，长期失眠已严重影响生活质量。建议：1.尽快就医，到睡眠专科或精神心理科就诊；2.建立良好的睡眠习惯，固定作息时间；3.白天适当增加活动，避免午睡过长；4.睡前放松，避免使用电子产品；5.多与家人朋友交流，保持心情愉悦。', '2026-08-22 10:30:00', '2026-08-22 10:30:00', 0);

-- ----------------------------
-- Table structure for community_activity
-- ----------------------------
DROP TABLE IF EXISTS `community_activity`;
CREATE TABLE `community_activity`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动 ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动标题',
  `cover_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图 URL',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '活动内容',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '活动地点',
  `registration_start_time` datetime NULL DEFAULT NULL COMMENT '报名开始时间',
  `registration_end_time` datetime NULL DEFAULT NULL COMMENT '报名结束时间',
  `activity_start_time` datetime NULL DEFAULT NULL COMMENT '活动开始时间',
  `activity_end_time` datetime NULL DEFAULT NULL COMMENT '活动结束时间',
  `max_participants` int NULL DEFAULT NULL COMMENT '人数上限',
  `current_participants` int NULL DEFAULT 0 COMMENT '当前报名人数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '草稿' COMMENT '状态：草稿/报名中/进行中/已结束',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区活动表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_activity
-- ----------------------------
INSERT INTO `community_activity` VALUES (1, '秋季太极拳培训班', NULL, '为丰富社区老年人文化生活，特邀请专业太极拳教练开展秋季太极拳培训班。学习内容包括24式简化太极拳基础动作、呼吸配合、养生功法等。适合各年龄段老年人参加，零基础也可学习。活动期间提供免费茶水和休息区。', '社区活动中心一楼大厅', '2026-08-15 00:00:00', '2026-08-30 23:59:59', '2026-09-01 09:00:00', '2026-09-30 11:00:00', 30, 2, '报名中', '2026-08-10 10:00:00', '2026-08-23 21:19:36', 0);
INSERT INTO `community_activity` VALUES (2, '心脑血管健康知识讲座', NULL, '邀请三甲医院心内科专家为社区老年人讲解心脑血管疾病预防知识。内容包括：高血压日常管理、高血脂饮食控制、脑卒中早期识别、冬季心脑血管保健等。讲座后设有免费咨询环节，专家一对一解答疑问。', '社区活动中心二楼会议室', '2026-08-20 00:00:00', '2026-09-05 23:59:59', '2026-09-08 14:00:00', '2026-09-08 16:30:00', 50, 2, '报名中', '2026-08-15 14:00:00', '2026-08-24 11:21:41', 0);
INSERT INTO `community_activity` VALUES (3, '社区书法比赛', NULL, '为传承中华传统文化，丰富老年人精神文化生活，举办社区书法比赛。比赛分为硬笔书法和软笔书法两个组别，参赛者可自选内容。邀请市书法家协会会员担任评委，设置一、二、三等奖及优秀奖，所有参赛者均可获得纪念品一份。', '社区活动中心三楼书画室', '2026-08-22 21:21:00', '2026-09-02 21:21:00', '2026-08-15 09:00:00', '2026-08-15 16:00:00', 30, 30, '报名中', '2026-07-25 10:00:00', '2026-08-23 21:23:57', 0);
INSERT INTO `community_activity` VALUES (4, '重阳节联欢晚会', NULL, '九九重阳节，浓浓敬老情。社区将举办重阳节联欢晚会，节目包括歌舞表演、戏曲选段、乐器演奏、互动游戏等。现场提供精美茶点，参与互动环节有机会赢取礼品。欢迎社区老年人及家属踊跃参加，共度温馨重阳。', '社区文化广场', '2026-09-01 00:00:00', '2026-10-10 23:59:59', '2026-10-17 18:30:00', '2026-10-17 21:00:00', 200, 0, '草稿', '2026-08-20 10:00:00', '2026-08-20 10:00:00', 0);
INSERT INTO `community_activity` VALUES (5, '春季健步走活动', NULL, '春暖花开，万物复苏。社区组织春季健步走活动，路线为社区公园环线，全程约3公里。活动设置打卡点，完成全程可获得纪念奖牌和积分奖励。沿途设有补给站，提供饮用水和小食品。适合全家参与，共享春日美好时光。', '社区公园正门集合', '2026-04-01 00:00:00', '2026-04-08 23:59:59', '2026-04-10 08:30:00', '2026-04-10 11:00:00', 100, 1, '已结束', '2026-03-20 10:00:00', '2026-04-10 11:00:00', 0);
INSERT INTO `community_activity` VALUES (6, '手工编织兴趣班', NULL, '社区开设手工编织兴趣班，邀请资深编织爱好者授课。学习内容包括毛线围巾、帽子、杯垫、小挂件等基础编织技法。材料包由社区统一提供，成品可带走自用或作为礼物赠送。编织活动有助于锻炼手部灵活性，预防认知衰退，欢迎感兴趣的居民报名参加。', '社区活动中心一楼手工室', '2026-08-25 00:00:00', '2026-09-10 23:59:59', '2026-09-12 14:00:00', '2026-10-24 16:00:00', 15, 2, '报名中', '2026-08-20 15:00:00', '2026-08-29 10:30:00', 0);
INSERT INTO `community_activity` VALUES (7, '中秋社区草坪音乐会', '/upload/activity/music.png', '邀请社区老年乐团现场表演经典曲目，提供茶水月饼', NULL, '2026-09-01 08:00:00', '2026-09-10 18:00:00', '2026-09-15 09:00:00', '2026-09-15 12:00:00', 50, 0, '报名中', '2026-08-25 19:43:04', '2026-08-25 19:53:43', 1);
INSERT INTO `community_activity` VALUES (8, '中秋社区草坪音乐会', '/upload/activity/music.png', '邀请社区老年乐团现场表演经典曲目，提供茶水月饼', NULL, '2026-09-01 08:00:00', '2026-09-10 18:00:00', '2026-09-15 09:00:00', '2026-09-15 12:00:00', 50, 0, '报名中', '2026-08-25 19:46:30', '2026-08-25 19:53:30', 1);

-- ----------------------------
-- Table structure for community_activity_copy1
-- ----------------------------
DROP TABLE IF EXISTS `community_activity_copy1`;
CREATE TABLE `community_activity_copy1`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动 ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动标题',
  `cover_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图 URL',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '活动内容',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '活动地点',
  `registration_start_time` datetime NULL DEFAULT NULL COMMENT '报名开始时间',
  `registration_end_time` datetime NULL DEFAULT NULL COMMENT '报名结束时间',
  `activity_start_time` datetime NULL DEFAULT NULL COMMENT '活动开始时间',
  `activity_end_time` datetime NULL DEFAULT NULL COMMENT '活动结束时间',
  `max_participants` int NULL DEFAULT NULL COMMENT '人数上限',
  `current_participants` int NULL DEFAULT 0 COMMENT '当前报名人数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '草稿' COMMENT '状态：草稿/报名中/进行中/已结束',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区活动表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of community_activity_copy1
-- ----------------------------
INSERT INTO `community_activity_copy1` VALUES (1, '秋季太极拳培训班', NULL, '为丰富社区老年人文化生活，特邀请专业太极拳教练开展秋季太极拳培训班。学习内容包括24式简化太极拳基础动作、呼吸配合、养生功法等。适合各年龄段老年人参加，零基础也可学习。活动期间提供免费茶水和休息区。', '社区活动中心一楼大厅', '2026-08-15 00:00:00', '2026-08-30 23:59:59', '2026-09-01 09:00:00', '2026-09-30 11:00:00', 30, 2, '报名中', '2026-08-10 10:00:00', '2026-08-23 21:19:36', 0);
INSERT INTO `community_activity_copy1` VALUES (2, '心脑血管健康知识讲座', NULL, '邀请三甲医院心内科专家为社区老年人讲解心脑血管疾病预防知识。内容包括：高血压日常管理、高血脂饮食控制、脑卒中早期识别、冬季心脑血管保健等。讲座后设有免费咨询环节，专家一对一解答疑问。', '社区活动中心二楼会议室', '2026-08-20 00:00:00', '2026-09-05 23:59:59', '2026-09-08 14:00:00', '2026-09-08 16:30:00', 50, 2, '报名中', '2026-08-15 14:00:00', '2026-08-24 11:21:41', 0);
INSERT INTO `community_activity_copy1` VALUES (3, '社区书法比赛', NULL, '为传承中华传统文化，丰富老年人精神文化生活，举办社区书法比赛。比赛分为硬笔书法和软笔书法两个组别，参赛者可自选内容。邀请市书法家协会会员担任评委，设置一、二、三等奖及优秀奖，所有参赛者均可获得纪念品一份。', '社区活动中心三楼书画室', '2026-08-22 21:21:00', '2026-09-02 21:21:00', '2026-08-15 09:00:00', '2026-08-15 16:00:00', 30, 30, '报名中', '2026-07-25 10:00:00', '2026-08-23 21:23:57', 0);
INSERT INTO `community_activity_copy1` VALUES (4, '重阳节联欢晚会', NULL, '九九重阳节，浓浓敬老情。社区将举办重阳节联欢晚会，节目包括歌舞表演、戏曲选段、乐器演奏、互动游戏等。现场提供精美茶点，参与互动环节有机会赢取礼品。欢迎社区老年人及家属踊跃参加，共度温馨重阳。', '社区文化广场', '2026-09-01 00:00:00', '2026-10-10 23:59:59', '2026-10-17 18:30:00', '2026-10-17 21:00:00', 200, 0, '草稿', '2026-08-20 10:00:00', '2026-08-20 10:00:00', 0);
INSERT INTO `community_activity_copy1` VALUES (5, '春季健步走活动', NULL, '春暖花开，万物复苏。社区组织春季健步走活动，路线为社区公园环线，全程约3公里。活动设置打卡点，完成全程可获得纪念奖牌和积分奖励。沿途设有补给站，提供饮用水和小食品。适合全家参与，共享春日美好时光。', '社区公园正门集合', '2026-04-01 00:00:00', '2026-04-08 23:59:59', '2026-04-10 08:30:00', '2026-04-10 11:00:00', 100, 1, '已结束', '2026-03-20 10:00:00', '2026-04-10 11:00:00', 0);
INSERT INTO `community_activity_copy1` VALUES (6, '手工编织兴趣班', NULL, '社区开设手工编织兴趣班，邀请资深编织爱好者授课。学习内容包括毛线围巾、帽子、杯垫、小挂件等基础编织技法。材料包由社区统一提供，成品可带走自用或作为礼物赠送。编织活动有助于锻炼手部灵活性，预防认知衰退，欢迎感兴趣的居民报名参加。', '社区活动中心一楼手工室', '2026-08-25 00:00:00', '2026-09-10 23:59:59', '2026-09-12 14:00:00', '2026-10-24 16:00:00', 15, 2, '报名中', '2026-08-20 15:00:00', '2026-08-29 10:30:00', 0);

-- ----------------------------
-- Table structure for health_guidance
-- ----------------------------
DROP TABLE IF EXISTS `health_guidance`;
CREATE TABLE `health_guidance`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '指导 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：饮食/运动/作息/数据小结',
  `indicator` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '触发指标：收缩压/舒张压/血糖/心率/BMI',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '指导内容',
  `is_read` tinyint NULL DEFAULT 0 COMMENT '是否已读：0 未读 / 1 已读',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_id` ASC, `type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '健康指导表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of health_guidance
-- ----------------------------
INSERT INTO `health_guidance` VALUES (1, 2, '饮食', '收缩压', '您最近的收缩压为135mmHg，略高于理想范围。建议饮食上减少钠盐摄入，每日不超过5克；多吃富含钾的食物，如香蕉、土豆、菠菜；避免腌制食品和加工肉类；增加蔬菜水果摄入，每日蔬菜不少于500克。', 1, '2026-08-21 09:40:00', '2026-08-21 10:00:00', 0);
INSERT INTO `health_guidance` VALUES (2, 2, '运动', NULL, '根据您的健康状况，建议每周进行3-5次中等强度有氧运动，每次30-45分钟。推荐运动：快走、太极拳、游泳、骑自行车。运动时注意监测心率，保持在（170-年龄）次/分左右。避免清晨空腹剧烈运动，运动前做好热身。', 0, '2026-08-21 09:40:00', '2026-08-21 09:40:00', 0);
INSERT INTO `health_guidance` VALUES (3, 2, '数据小结', NULL, '本周健康数据小结：血压平均128/82mmHg，心率平均75次/分，体重70kg，BMI 22.9（正常）。整体指标在正常范围内，血压略有波动。建议继续保持良好的生活习惯，定期监测血压，如持续偏高请及时就医。', 1, '2026-08-21 08:00:00', '2026-08-21 09:30:00', 0);
INSERT INTO `health_guidance` VALUES (4, 3, '作息', NULL, '您的睡眠质量良好，每天保持7-8小时睡眠非常棒！建议继续保持规律作息，每天固定时间上床和起床。睡前1小时避免使用电子产品，可听轻音乐或阅读帮助入睡。卧室保持安静、黑暗、温度适宜（18-22℃）。', 1, '2026-08-20 15:00:00', '2026-08-20 16:00:00', 0);
INSERT INTO `health_guidance` VALUES (5, 4, '饮食', '血糖', '您的空腹血糖为7.2mmol/L，偏高。糖尿病患者饮食建议：1.主食选择低GI食物，如糙米、燕麦、全麦面包，每餐主食量控制在一个拳头大小；2.多吃绿叶蔬菜，先吃菜后吃饭有助于控制血糖；3.蛋白质选择鱼、禽、蛋、豆制品；4.水果选择低糖种类，在两餐之间食用，每次不超过200克；5.严格禁止含糖饮料。', 0, '2026-08-19 10:30:00', '2026-08-19 10:30:00', 0);
INSERT INTO `health_guidance` VALUES (6, 4, '运动', NULL, '糖尿病患者运动建议：选择在餐后1小时运动，避免空腹运动导致低血糖。推荐快走、太极拳、骑自行车等中等强度运动，每次30分钟，每周至少5次。运动时随身携带糖果或饼干，以备低血糖时食用。运动前后注意监测血糖。', 0, '2026-08-19 10:30:00', '2026-08-19 10:30:00', 0);
INSERT INTO `health_guidance` VALUES (7, 5, '运动', NULL, '您有膝关节疼痛症状，运动时需特别注意保护关节。推荐对膝关节友好的运动：1.游泳，水的浮力可减轻关节负担；2.骑自行车，调整座椅高度避免过度屈膝；3.平地散步，选择平整路面；4.直腿抬高训练，增强大腿肌肉力量保护膝关节。应避免爬山、爬楼梯、深蹲、跑步、跳跃等运动。', 1, '2026-08-22 17:00:00', '2026-08-23 09:00:00', 0);
INSERT INTO `health_guidance` VALUES (8, 6, '数据小结', NULL, '本月健康数据小结：血压平均120/75mmHg，心率平均68次/分，体重68kg，BMI 22.8（正常）。各项指标均在优秀范围内！您坚持运动和规律作息的习惯非常好，继续保持。建议每年进行一次全面体检，关注骨密度和心脑血管健康。', 1, '2026-08-18 08:00:00', '2026-08-18 10:00:00', 0);
INSERT INTO `health_guidance` VALUES (9, 7, '作息', NULL, '您长期失眠，严重影响生活质量，需要重点改善。建议：1.建立睡眠仪式，每天固定时间上床，睡前温水泡脚15分钟；2.卧室只用于睡眠，不在床上看电视、玩手机；3.白天增加户外活动，接受阳光照射，午睡不超过20分钟；4.下午4点后避免咖啡、浓茶；5.如调整2周后仍无改善，建议到睡眠专科就诊。', 0, '2026-08-22 11:00:00', '2026-08-22 11:00:00', 0);
INSERT INTO `health_guidance` VALUES (10, 8, '饮食', 'BMI', '您的BMI为26.5，属于超重范围。建议通过饮食和运动控制体重：1.控制总热量摄入，每餐七八分饱；2.减少高油高糖食物，避免油炸食品和甜食；3.增加蛋白质和膳食纤维摄入，增加饱腹感；4.每天饮水1500-2000ml；5.配合每周5次、每次40分钟的有氧运动。目标是每月减重1-2kg，循序渐进。', 0, '2026-08-28 10:00:00', '2026-08-28 10:00:00', 0);

-- ----------------------------
-- Table structure for health_record
-- ----------------------------
DROP TABLE IF EXISTS `health_record`;
CREATE TABLE `health_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `systolic` int NULL DEFAULT NULL COMMENT '收缩压（mmHg）',
  `diastolic` int NULL DEFAULT NULL COMMENT '舒张压（mmHg）',
  `blood_sugar` decimal(4, 1) NULL DEFAULT NULL COMMENT '血糖（mmol/L）',
  `heart_rate` int NULL DEFAULT NULL COMMENT '心率（次/分）',
  `weight` decimal(4, 1) NULL DEFAULT NULL COMMENT '体重（kg）',
  `bmi` decimal(3, 1) NULL DEFAULT NULL COMMENT 'BMI 指数',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注（AES 加密）',
  `recorded_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_user_recorded`(`user_id` ASC, `recorded_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 24 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '健康记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of health_record
-- ----------------------------
INSERT INTO `health_record` VALUES (1, 2, 125, 80, 5.2, 75, 70.0, 22.9, '早餐后测量', '2026-08-21 09:16:59', NULL, '2026-08-21 09:37:49', 0);
INSERT INTO `health_record` VALUES (2, 2, 125, 80, 5.2, 75, 70.0, 22.9, '早餐后测量', '2026-08-21 09:19:16', NULL, '2026-08-21 09:37:49', 0);
INSERT INTO `health_record` VALUES (3, 2, 125, 80, 5.2, 75, 70.0, 22.9, '早餐后测量', '2026-08-21 09:22:39', NULL, '2026-08-21 09:37:49', 0);
INSERT INTO `health_record` VALUES (4, 2, 125, 80, 5.2, 75, 70.0, 22.9, '早餐后测量', '2026-08-21 09:40:15', '2026-08-21 09:40:14', '2026-08-21 09:40:14', 0);
INSERT INTO `health_record` VALUES (5, 2, 135, 85, 5.8, 78, 70.5, 23.0, '晨起空腹测量', '2026-08-20 07:30:00', '2026-08-20 07:30:00', '2026-08-20 07:30:00', 0);
INSERT INTO `health_record` VALUES (6, 2, 128, 82, 6.1, 76, 70.0, 22.9, '晚餐后2小时', '2026-08-19 20:00:00', '2026-08-19 20:00:00', '2026-08-19 20:00:00', 0);
INSERT INTO `health_record` VALUES (7, 2, 130, 80, 5.5, 74, 70.2, 22.9, '午餐后测量', '2026-08-18 13:00:00', '2026-08-18 13:00:00', '2026-08-18 13:00:00', 0);
INSERT INTO `health_record` VALUES (8, 3, 118, 72, 5.0, 68, 58.0, 22.1, '晨起测量，状态良好', '2026-08-21 07:00:00', '2026-08-21 07:00:00', '2026-08-21 07:00:00', 0);
INSERT INTO `health_record` VALUES (9, 3, 120, 75, 5.2, 70, 58.5, 22.3, '运动后测量', '2026-08-20 18:00:00', '2026-08-20 18:00:00', '2026-08-20 18:00:00', 0);
INSERT INTO `health_record` VALUES (10, 3, 115, 70, 4.8, 65, 58.0, 22.1, '睡前测量', '2026-08-19 22:00:00', '2026-08-19 22:00:00', '2026-08-19 22:00:00', 0);
INSERT INTO `health_record` VALUES (11, 4, 145, 90, 7.2, 82, 75.0, 25.9, '空腹测量，血糖偏高', '2026-08-21 06:30:00', '2026-08-21 06:30:00', '2026-08-21 06:30:00', 0);
INSERT INTO `health_record` VALUES (12, 4, 150, 92, 8.5, 85, 75.5, 26.1, '早餐后2小时', '2026-08-20 09:30:00', '2026-08-20 09:30:00', '2026-08-20 09:30:00', 0);
INSERT INTO `health_record` VALUES (13, 4, 140, 88, 6.8, 80, 75.0, 25.9, '午餐前测量', '2026-08-19 11:30:00', '2026-08-19 11:30:00', '2026-08-19 11:30:00', 0);
INSERT INTO `health_record` VALUES (14, 5, 122, 78, 5.3, 72, 55.0, 22.0, '晨起测量', '2026-08-21 07:15:00', '2026-08-21 07:15:00', '2026-08-21 07:15:00', 0);
INSERT INTO `health_record` VALUES (15, 5, 125, 80, 5.6, 75, 55.5, 22.2, '散步后测量', '2026-08-20 19:00:00', '2026-08-20 19:00:00', '2026-08-20 19:00:00', 0);
INSERT INTO `health_record` VALUES (16, 6, 118, 70, 4.9, 65, 68.0, 22.8, '晨跑后测量', '2026-08-21 07:30:00', '2026-08-21 07:30:00', '2026-08-21 07:30:00', 0);
INSERT INTO `health_record` VALUES (17, 6, 120, 72, 5.1, 68, 68.0, 22.8, '午休后测量', '2026-08-20 15:00:00', '2026-08-20 15:00:00', '2026-08-20 15:00:00', 0);
INSERT INTO `health_record` VALUES (18, 7, 138, 88, 6.2, 78, 60.0, 23.4, '晨起测量，昨晚睡眠不好', '2026-08-21 08:00:00', '2026-08-21 08:00:00', '2026-08-21 08:00:00', 0);
INSERT INTO `health_record` VALUES (19, 7, 142, 90, 6.5, 80, 60.5, 23.6, '失眠后测量', '2026-08-20 09:00:00', '2026-08-20 09:00:00', '2026-08-20 09:00:00', 0);
INSERT INTO `health_record` VALUES (20, 8, 132, 84, 5.9, 76, 82.0, 26.5, '晨起空腹测量', '2026-08-21 07:00:00', '2026-08-21 07:00:00', '2026-08-21 07:00:00', 0);
INSERT INTO `health_record` VALUES (21, 2, 120, 80, 5.6, 72, 62.0, 20.2, '今日状态良好', '2026-08-24 09:20:46', '2026-08-24 09:20:45', '2026-08-24 09:20:45', 0);
INSERT INTO `health_record` VALUES (22, 1, 120, 80, 5.6, 72, 62.0, 19.6, '今日状态良好', '2026-08-26 08:56:46', '2026-08-26 08:56:46', '2026-08-26 08:56:46', 0);
INSERT INTO `health_record` VALUES (23, 2, 120, 80, 5.6, 72, 62.0, 20.2, '今日状态良好', '2026-08-26 20:08:38', '2026-08-26 20:08:38', '2026-08-26 20:08:38', 0);

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息 ID',
  `user_id` bigint NOT NULL COMMENT '接收用户 ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '消息内容',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '消息类型：预约/活动/系统/健康提醒',
  `is_read` tinyint NULL DEFAULT 0 COMMENT '是否已读：0 未读 / 1 已读',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_is_read`(`is_read` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '站内消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (1, 2, '体检预约确认', '您已成功预约基础体检套餐，预约时间：2026年09月01日 08:00-09:00。请空腹前往体检中心，携带身份证。如有疑问请联系社区服务中心。', '预约', 1, '2026-08-25 14:05:00', '2026-08-25 15:00:00', 0);
INSERT INTO `message` VALUES (2, 2, '活动报名成功', '您已成功报名\"秋季太极拳培训班\"，活动时间：2026年09月01日起每周二、四上午9:00-11:00，地点：社区活动中心一楼大厅。请穿着舒适运动服装和运动鞋参加。', '活动', 1, '2026-08-20 10:35:00', '2026-08-20 11:00:00', 0);
INSERT INTO `message` VALUES (3, 2, '健康提醒：血压偏高', '您最近一次测量的收缩压为135mmHg，略高于理想范围。建议注意饮食清淡，减少盐分摄入，保持规律运动，定期监测血压。如持续偏高请及时就医。', '健康提醒', 0, '2026-08-21 09:45:00', '2026-08-21 09:45:00', 0);
INSERT INTO `message` VALUES (4, 2, '体检报告已上传', '您的基础体检报告已上传，请在\"体检预约-报告查看\"中查看详细报告。如有疑问可预约社区医生进行报告解读。', '预约', 1, '2026-08-26 10:05:00', '2026-08-26 14:00:00', 0);
INSERT INTO `message` VALUES (5, 3, '活动报名成功', '您已成功报名\"秋季太极拳培训班\"，活动时间：2026年09月01日起每周二、四上午9:00-11:00，地点：社区活动中心一楼大厅。', '活动', 1, '2026-08-21 09:20:00', '2026-08-21 10:00:00', 0);
INSERT INTO `message` VALUES (6, 3, '体检预约确认', '您已成功预约中老年心脑专项套餐，预约时间：2026年08月26日 08:00-09:00。请空腹前往体检中心。', '预约', 1, '2026-08-21 09:35:00', '2026-08-21 10:00:00', 0);
INSERT INTO `message` VALUES (7, 4, '体检预约确认', '您已成功预约基础体检套餐，预约时间：2026年09月01日 08:00-09:00。请空腹前往体检中心。', '预约', 0, '2026-08-25 14:05:00', '2026-08-25 14:05:00', 0);
INSERT INTO `message` VALUES (8, 4, '健康提醒：血糖偏高', '您最近一次测量的空腹血糖为7.2mmol/L，偏高。建议严格控制饮食，减少碳水化合物摄入，按时服药，定期监测血糖。', '健康提醒', 0, '2026-08-21 06:35:00', '2026-08-21 06:35:00', 0);
INSERT INTO `message` VALUES (9, 5, '活动报名成功', '您已成功报名\"心脑血管健康知识讲座\"，活动时间：2026年09月08日 14:00-16:30，地点：社区活动中心二楼会议室。', '活动', 0, '2026-08-26 16:50:00', '2026-08-26 16:50:00', 0);
INSERT INTO `message` VALUES (10, 6, '活动签到成功', '您已成功签到\"社区书法比赛\"，获得50积分奖励。感谢您的参与！', '活动', 1, '2026-08-15 09:15:00', '2026-08-15 10:00:00', 0);
INSERT INTO `message` VALUES (11, 7, '预约已取消', '您的基础体检套餐预约已取消，扣除的积分已退还至您的账户。如有需要可重新预约。', '预约', 1, '2026-08-16 09:05:00', '2026-08-16 10:00:00', 0);
INSERT INTO `message` VALUES (12, 8, '新活动推荐', '社区新推出\"手工编织兴趣班\"，每周六下午2:00-4:00在社区活动中心一楼手工室开展。材料包由社区提供，欢迎报名参加！', '系统', 0, '2026-08-28 09:05:00', '2026-08-28 09:05:00', 0);
INSERT INTO `message` VALUES (13, 2, '高温防暑温馨提示', '近期社区气温偏高，请各位老人在午后尽量减少户外活动，多饮温水。', '健康提醒', 0, '2026-08-25 20:36:14', '2026-08-25 20:36:14', 0);
INSERT INTO `message` VALUES (14, 2, '高温防暑温馨提示', '近期社区气温偏高，请各位老人在午后尽量减少户外活动，多饮温水。', '健康提醒', 0, '2026-08-25 20:39:02', '2026-08-25 20:39:02', 0);
INSERT INTO `message` VALUES (15, 1, '中秋社区免费体检通知', '中秋期间社区提供免费血压、血糖基础筛查，欢迎各位会员预约。', '系统公告', 0, '2026-08-25 20:40:18', '2026-08-25 20:40:18', 0);
INSERT INTO `message` VALUES (16, 2, '中秋社区免费体检通知', '中秋期间社区提供免费血压、血糖基础筛查，欢迎各位会员预约。', '系统公告', 0, '2026-08-25 20:40:18', '2026-08-25 20:40:18', 0);

-- ----------------------------
-- Table structure for permission
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限 ID',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限编码（如 member:health:list）',
  `permission_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_permission_code`(`permission_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of permission
-- ----------------------------
INSERT INTO `permission` VALUES (1, 'member:health:record', '会员健康记录管理', '会员可查看和录入自己的健康记录', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (2, 'member:appointment:manage', '会员体检预约管理', '会员可预约、取消体检，查看报告', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (3, 'member:activity:join', '会员活动参与', '会员可报名社区活动、签到', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (4, 'member:assessment:do', '会员健康评测', '会员可完成健康评测问卷，查看结果', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (5, 'member:ai:chat', '会员AI对话', '会员可使用AI健康顾问对话功能', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (6, 'admin:user:manage', '管理员用户管理', '管理员可查看、编辑、禁用会员账号', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (7, 'admin:activity:manage', '管理员活动管理', '管理员可创建、编辑、发布社区活动', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (8, 'admin:appointment:manage', '管理员预约管理', '管理员可管理体检套餐、时段，上传报告', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (9, 'admin:questionnaire:manage', '管理员问卷管理', '管理员可创建、编辑、发布健康评测问卷', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `permission` VALUES (10, 'admin:system:config', '管理员系统配置', '管理员可管理系统配置、权限角色', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);

-- ----------------------------
-- Table structure for permission_resource
-- ----------------------------
DROP TABLE IF EXISTS `permission_resource`;
CREATE TABLE `permission_resource`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联 ID',
  `permission_id` bigint NOT NULL COMMENT '权限 ID',
  `resource_id` bigint NOT NULL COMMENT '资源 ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_permission_resource`(`permission_id` ASC, `resource_id` ASC) USING BTREE,
  INDEX `idx_resource_id`(`resource_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限资源关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of permission_resource
-- ----------------------------
INSERT INTO `permission_resource` VALUES (1, 1, 1, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (2, 1, 2, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (3, 2, 3, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (4, 2, 4, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (5, 3, 5, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (6, 3, 6, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (7, 4, 7, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (8, 5, 8, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (9, 6, 9, '2026-08-18 13:40:12');
INSERT INTO `permission_resource` VALUES (10, 7, 10, '2026-08-18 13:40:12');

-- ----------------------------
-- Table structure for point_transaction
-- ----------------------------
DROP TABLE IF EXISTS `point_transaction`;
CREATE TABLE `point_transaction`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '流水 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：注册赠送/活动签到/评测完成/体检预约/管理员调整/积分过期',
  `change_amount` int NOT NULL COMMENT '变动积分（正=获得，负=扣减）',
  `balance_after` int NOT NULL COMMENT '变动后积分余额',
  `remain_amount` int NOT NULL DEFAULT 0 COMMENT '获得批次剩余可用积分（用于 FIFO 过期与核算）',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '获得类流水过期时间（+1年）',
  `batch_tx_id` bigint NULL DEFAULT NULL COMMENT '消耗类流水关联的扣减批次 ID',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '业务说明',
  `ref_id` bigint NULL DEFAULT NULL COMMENT '关联业务记录 ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除（取消预约退还时置为 1）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_expire_remain`(`expire_time` ASC, `remain_amount` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分流水表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of point_transaction
-- ----------------------------
INSERT INTO `point_transaction` VALUES (6, 3, '注册赠送', 100, 100, 100, '2027-08-20 09:00:00', NULL, '新用户注册赠送积分', NULL, '2026-08-20 09:00:00', '2026-08-20 09:00:00', 0);
INSERT INTO `point_transaction` VALUES (7, 3, '评测完成', 20, 120, 20, '2027-08-20 14:30:00', NULL, '完成健康评测赠送积分', 2, '2026-08-20 14:30:00', '2026-08-20 14:30:00', 0);
INSERT INTO `point_transaction` VALUES (8, 3, '活动签到', 50, 170, 50, '2027-09-01 08:58:00', NULL, '秋季太极拳培训班签到奖励', 2, '2026-09-01 08:58:00', '2026-09-01 08:58:00', 0);
INSERT INTO `point_transaction` VALUES (9, 3, '体检预约', -1000, 0, 0, NULL, 6, '预约中老年心脑专项套餐扣减积分', 2, '2026-08-21 09:30:00', '2026-08-21 09:30:00', 0);
INSERT INTO `point_transaction` VALUES (10, 3, '管理员调整', 800, 800, 800, '2027-08-25 10:00:00', NULL, '管理员调整积分', NULL, '2026-08-25 10:00:00', '2026-08-25 10:00:00', 0);
INSERT INTO `point_transaction` VALUES (11, 4, '注册赠送', 100, 100, 100, '2027-08-15 10:00:00', NULL, '新用户注册赠送积分', NULL, '2026-08-15 10:00:00', '2026-08-15 10:00:00', 0);
INSERT INTO `point_transaction` VALUES (12, 4, '评测完成', 20, 120, 20, '2027-08-18 09:00:00', NULL, '完成健康评测赠送积分', 3, '2026-08-18 09:00:00', '2026-08-18 09:00:00', 0);
INSERT INTO `point_transaction` VALUES (13, 4, '体检预约', -500, 620, 0, NULL, 11, '预约基础体检套餐扣减积分', 3, '2026-08-25 14:00:00', '2026-08-25 14:00:00', 0);
INSERT INTO `point_transaction` VALUES (14, 4, '管理员调整', 880, 1500, 880, '2027-08-26 10:00:00', NULL, '管理员调整积分', NULL, '2026-08-26 10:00:00', '2026-08-26 10:00:00', 0);
INSERT INTO `point_transaction` VALUES (15, 6, '活动签到', 50, 2250, 50, '2027-08-15 09:10:00', NULL, '社区书法比赛签到奖励', 6, '2026-08-15 09:10:00', '2026-08-15 09:10:00', 0);
INSERT INTO `point_transaction` VALUES (16, 2, '活动签到', 100, 100, 0, '2027-02-24 09:28:18', NULL, '太极拳活动签到奖励', NULL, '2026-08-14 09:28:18', '2026-08-24 11:03:16', 0);
INSERT INTO `point_transaction` VALUES (17, 2, '新用户注册', 500, 600, 100, '2027-08-24 09:28:18', NULL, '注册赠送积分', NULL, '2026-08-22 09:28:18', '2026-08-24 11:03:16', 0);
INSERT INTO `point_transaction` VALUES (18, 2, '体检预约', -100, 500, 0, NULL, 16, '体检预约扣除积分（基础体检套餐）', 11, '2026-08-24 09:33:21', '2026-08-24 10:09:05', 1);
INSERT INTO `point_transaction` VALUES (19, 2, '体检预约', -400, 100, 0, NULL, 17, '体检预约扣除积分（基础体检套餐）', 11, '2026-08-24 09:33:21', '2026-08-24 10:09:05', 1);
INSERT INTO `point_transaction` VALUES (20, 2, '体检预约', -100, 500, 0, NULL, 16, '体检预约扣除积分（基础体检套餐）', 13, '2026-08-24 11:03:16', '2026-08-24 11:03:16', 0);
INSERT INTO `point_transaction` VALUES (21, 2, '体检预约', -400, 100, 0, NULL, 17, '体检预约扣除积分（基础体检套餐）', 13, '2026-08-24 11:03:16', '2026-08-24 11:03:16', 0);
INSERT INTO `point_transaction` VALUES (22, 2, '管理员调增', 200, 300, 200, '2027-08-25 13:55:54', NULL, '社区志愿服务特别奖励积分', NULL, '2026-08-25 13:55:54', '2026-08-25 13:55:54', 0);

-- ----------------------------
-- Table structure for question
-- ----------------------------
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '题目 ID',
  `questionnaire_id` bigint NOT NULL COMMENT '问卷 ID',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '题目内容',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：单选/多选/文本',
  `options` json NULL COMMENT '选项 JSON 数组（含 text、score、meaning）',
  `score_mode` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '计分' COMMENT '计分模式：计分/非计分',
  `max_score` int NOT NULL DEFAULT 0 COMMENT '题目满分',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序号',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_questionnaire_id`(`questionnaire_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '问卷题目表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of question
-- ----------------------------
INSERT INTO `question` VALUES (1, 1, '您的年龄段是？', '单选', '[{\"text\": \"18-30岁\", \"meaning\": \"青壮年人群，身体机能良好\"}, {\"text\": \"31-45岁\", \"meaning\": \"中年人群，机能开始缓慢下降\"}, {\"text\": \"46-60岁\", \"meaning\": \"中老年人群，慢病风险逐渐上升\"}, {\"text\": \"60岁以上\", \"meaning\": \"老年人群，慢病风险相对较高\"}]', '非计分', 0, 1, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `question` VALUES (2, 1, '您的睡眠质量如何？', '单选', '[{\"text\": \"很好，每天睡 7-8 小时\", \"score\": 10, \"meaning\": \"睡眠充足，质量良好\"}, {\"text\": \"一般，偶尔失眠\", \"score\": 6, \"meaning\": \"睡眠基本正常，偶有波动\"}, {\"text\": \"较差，经常失眠\", \"score\": 3, \"meaning\": \"存在睡眠障碍，需引起关注\"}, {\"text\": \"非常差，严重影响生活\", \"score\": 1, \"meaning\": \"严重睡眠障碍，建议就医\"}]', '计分', 10, 2, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `question` VALUES (3, 1, '您每周运动几次？', '单选', '[{\"text\": \"几乎不运动\", \"score\": 1, \"meaning\": \"缺乏运动，体能下降风险高\"}, {\"text\": \"1-2 次\", \"score\": 4, \"meaning\": \"运动量偏少，建议增加\"}, {\"text\": \"3-4 次\", \"score\": 8, \"meaning\": \"运动量适中，习惯良好\"}, {\"text\": \"5 次以上\", \"score\": 10, \"meaning\": \"运动频繁，习惯优良\"}]', '计分', 10, 3, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `question` VALUES (4, 1, '请简要描述您近期的身体不适或关注重点', '文本', NULL, '非计分', 10, 4, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `question` VALUES (5, 3, '您最近的睡眠质量如何？(调整版)', '单选', '[{\"text\": \"很好\", \"score\": 8, \"meaning\": \"睡眠良好\"}, {\"text\": \"一般\", \"score\": 4, \"meaning\": \"偶有失眠\"}, {\"text\": \"较差\", \"score\": 1, \"meaning\": \"严重失眠\"}]', '计分', 8, 2, '2026-08-25 21:38:30', '2026-08-25 21:41:14', 0);
INSERT INTO `question` VALUES (6, 3, '您最近的睡眠质量如何？', '单选', '[{\"text\": \"很好，每天睡7-8小时\", \"score\": 10, \"meaning\": \"睡眠充足\"}, {\"text\": \"一般，偶尔失眠\", \"score\": 6, \"meaning\": \"偶有失眠\"}, {\"text\": \"较差，经常失眠\", \"score\": 2, \"meaning\": \"严重失眠\"}]', '计分', 10, 2, '2026-08-25 21:39:28', '2026-08-25 21:50:14', 1);
INSERT INTO `question` VALUES (7, 3, '您每周参与户外运动的频率？', '单选', '[{\"text\": \"几乎不运动\", \"score\": 1, \"meaning\": \"缺乏锻炼\"}, {\"text\": \"1-2次\", \"score\": 4, \"meaning\": \"运动量偏少\"}, {\"text\": \"3次以上\", \"score\": 10, \"meaning\": \"运动习惯良好\"}]', '计分', 10, 3, '2026-08-25 21:39:58', '2026-08-25 21:39:58', 0);
INSERT INTO `question` VALUES (8, 3, '请简要描述您目前主要服用的慢性病药物或身体不适', '文本', NULL, '非计分', 0, 4, '2026-08-25 21:40:16', '2026-08-25 21:40:16', 0);

-- ----------------------------
-- Table structure for questionnaire
-- ----------------------------
DROP TABLE IF EXISTS `questionnaire`;
CREATE TABLE `questionnaire`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '问卷 ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '问卷标题',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '问卷描述',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '草稿' COMMENT '状态：草稿/已发布',
  `total_score` int NOT NULL DEFAULT 0 COMMENT '问卷满分（计分题满分之和）',
  `pass_score` int NOT NULL DEFAULT 60 COMMENT '及格分数线（百分制）',
  `grade_rules` json NULL COMMENT '评分等级规则 JSON',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '健康评测问卷表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of questionnaire
-- ----------------------------
INSERT INTO `questionnaire` VALUES (1, '基础健康状况调查问卷', '通过基础生活习惯与指标了解您的身体状态', '已发布', 20, 60, '[{\"min\": 90, \"label\": \"优秀\", \"description\": \"整体健康状况良好，请继续保持\"}, {\"min\": 80, \"label\": \"良好\", \"description\": \"整体状况较好，个别生活习惯需注意优化\"}, {\"min\": 60, \"label\": \"及格\", \"description\": \"整体状况一般，建议加强日常健康管理\"}, {\"min\": 0, \"label\": \"需关注\", \"description\": \"健康风险偏高，建议预约专业体检或线下就诊\"}]', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `questionnaire` VALUES (2, '基础健康状况调查问卷', '通过简单的问题了解您的基本健康状况', '草稿', 0, 60, '[{\"min\": 90, \"label\": \"优秀\", \"description\": \"整体健康状况良好\"}, {\"min\": 80, \"label\": \"良好\", \"description\": \"整体状况较好，个别指标需关注\"}, {\"min\": 60, \"label\": \"及格\", \"description\": \"整体状况一般，建议加强健康管理\"}, {\"min\": 0, \"label\": \"需关注\", \"description\": \"整体状况欠佳，建议及时就医咨询\"}]', '2026-08-25 21:33:04', '2026-08-25 21:33:04', 0);
INSERT INTO `questionnaire` VALUES (3, '老年人综合健康状况评估问卷(已发布版)', '通过科学评分体系评估身体素质', '已发布', 18, 60, '[{\"min\": 90, \"label\": \"优秀\"}, {\"min\": 60, \"label\": \"及格\"}, {\"min\": 0, \"label\": \"需关注\"}]', '2026-08-25 21:37:32', '2026-08-25 21:50:14', 0);

-- ----------------------------
-- Table structure for refresh_token
-- ----------------------------
DROP TABLE IF EXISTS `refresh_token`;
CREATE TABLE `refresh_token`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `token` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Refresh Token 值',
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_expire_time`(`expire_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 36 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '刷新令牌表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of refresh_token
-- ----------------------------
INSERT INTO `refresh_token` VALUES (34, 2, 'eyJhbGciOiJIUzUxMiJ9.eyJqdGkiOiJjOTQ1MDYxYWY4ODg0MWFkYTVmNDE0MTgyZjI1MmZkOSIsInN1YiI6IjIiLCJ0b2tlbl90eXBlIjoiUkVGUkVTSCIsImlhdCI6MTc4Nzc1MTI2NywiZXhwIjoxNzg4MzU2MDY3fQ.Q7-dyIpmkL6IUMs5DQ5TWvKtXoIff5pGIia5jX7-ejxFDLNAfwgfVlFexqrnMZVgKLPXeAn_jimEAUIuYADefg', '2026-09-02 21:34:28', '2026-08-26 21:34:27');
INSERT INTO `refresh_token` VALUES (35, 1, 'eyJhbGciOiJIUzUxMiJ9.eyJqdGkiOiIzMjliY2M2MjFlMjk0NjFjOGU5NmM0OWNhNmNlMDg2OSIsInN1YiI6IjEiLCJ0b2tlbl90eXBlIjoiUkVGUkVTSCIsImlhdCI6MTc4Nzc1MTI5MSwiZXhwIjoxNzg4MzU2MDkxfQ.mgd5uoKx9rfo4Ul8i1d2mhUYmMItLvUPJl0jkcFYkh_wI09F78re-KoYBV2xn_xSDv6zCPKfn2KMIzxsnKJ5EA', '2026-09-02 21:34:51', '2026-08-26 21:34:51');

-- ----------------------------
-- Table structure for resource
-- ----------------------------
DROP TABLE IF EXISTS `resource`;
CREATE TABLE `resource`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '资源 ID',
  `resource_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '资源编码',
  `resource_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '资源名称',
  `resource_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '资源类型：接口/菜单/按钮',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资源路径模式（如 /api/member/health/**）',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父资源 ID',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序号',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type`(`resource_type` ASC) USING BTREE,
  INDEX `idx_parent`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '受控资源表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of resource
-- ----------------------------
INSERT INTO `resource` VALUES (1, 'member:health:list', '健康记录列表', '接口', '/api/member/health/list', 0, 1, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (2, 'member:health:add', '添加健康记录', '接口', '/api/member/health/add', 0, 2, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (3, 'member:appointment:list', '体检预约列表', '接口', '/api/member/appointment/list', 0, 3, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (4, 'member:appointment:book', '预约体检', '接口', '/api/member/appointment/book', 0, 4, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (5, 'member:activity:list', '活动列表', '接口', '/api/member/activity/list', 0, 5, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (6, 'member:activity:join', '报名活动', '接口', '/api/member/activity/join', 0, 6, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (7, 'member:assessment:submit', '提交评测', '接口', '/api/member/assessment/submit', 0, 7, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (8, 'member:ai:chat', 'AI对话', '接口', '/api/member/ai/chat', 0, 8, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (9, 'admin:user:list', '用户管理列表', '接口', '/api/admin/user/list', 0, 9, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (10, 'admin:activity:create', '创建活动', '接口', '/api/admin/activity/create', 0, 10, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (11, 'admin:appointment:uploadReport', '上传体检报告', '接口', '/api/admin/appointment/uploadReport', 0, 11, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (12, 'admin:questionnaire:create', '创建问卷', '接口', '/api/admin/questionnaire/create', 0, 12, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (13, 'admin:system:config', '系统配置管理', '接口', '/api/admin/system/config/**', 0, 13, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (14, 'menu:member:health', '健康管理菜单', '菜单', '/member/health', 0, 14, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `resource` VALUES (15, 'menu:admin:dashboard', '管理后台首页', '菜单', '/admin/dashboard', 0, 15, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色 ID',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色编码：MEMBER/ADMIN',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1 启用 / 0 停用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, 'ADMIN', '系统管理员', '具有社区后台全量管理权限', 1, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `role` VALUES (2, 'MEMBER', '社区会员', '具有移动端所有会员功能权限', 1, '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);

-- ----------------------------
-- Table structure for role_permission
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联 ID',
  `role_id` bigint NOT NULL COMMENT '角色 ID',
  `permission_id` bigint NOT NULL COMMENT '权限 ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_permission`(`role_id` ASC, `permission_id` ASC) USING BTREE,
  INDEX `idx_permission_id`(`permission_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of role_permission
-- ----------------------------
INSERT INTO `role_permission` VALUES (1, 1, 6, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (2, 1, 7, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (3, 1, 8, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (4, 1, 9, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (5, 1, 10, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (6, 2, 1, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (7, 2, 2, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (8, 2, 3, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (9, 2, 4, '2026-08-18 13:40:12');
INSERT INTO `role_permission` VALUES (10, 2, 5, '2026-08-18 13:40:12');

-- ----------------------------
-- Table structure for sms_code
-- ----------------------------
DROP TABLE IF EXISTS `sms_code`;
CREATE TABLE `sms_code`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录 ID',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '手机号',
  `code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '验证码',
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `used` tinyint NULL DEFAULT 0 COMMENT '是否已使用：0 未使用 / 1 已使用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_expire_time`(`expire_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '短信验证码表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sms_code
-- ----------------------------
INSERT INTO `sms_code` VALUES (1, '13800138000', '123456', '2026-08-21 09:00:00', 1, '2026-08-21 08:55:00');
INSERT INTO `sms_code` VALUES (2, '13800138000', '654321', '2026-08-21 09:10:00', 1, '2026-08-21 09:05:00');
INSERT INTO `sms_code` VALUES (3, '13900001111', '111111', '2026-08-20 15:00:00', 1, '2026-08-20 14:55:00');
INSERT INTO `sms_code` VALUES (4, '13700002222', '222222', '2026-08-22 10:30:00', 0, '2026-08-22 10:25:00');
INSERT INTO `sms_code` VALUES (5, '13600003333', '333333', '2026-08-25 16:00:00', 0, '2026-08-25 15:55:00');

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置 ID',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '配置值',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'ai_chat_system_prompt', '你是一位专业的社区养老健康顾问，请用亲切、严谨、易懂的语言回答老年人的健康问题。', 'AI 对话系统提示词', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `sys_config` VALUES (2, 'register_bonus_points', '200', '新用户注册赠送积分', '2026-08-18 13:40:12', '2026-08-25 21:02:34', 0);
INSERT INTO `sys_config` VALUES (3, 'checkin_bonus_points', '50', '社区活动签到赠送积分', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `sys_config` VALUES (4, 'assessment_bonus_points', '20', '完成健康评测赠送积分', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `sys_config` VALUES (5, 'health_assessment_min_score', '60', '健康评测及格基准分', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `sys_config` VALUES (6, 'access_token_expire_hours', '2', 'Access Token 有效期（小时）', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `sys_config` VALUES (7, 'refresh_token_expire_days', '7', 'Refresh Token 有效期（天）', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典ID',
  `dict_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典类型，例如 exam_project / exam_time_slot',
  `dict_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典编码，例如 blood_test / morning',
  `dict_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典名称，例如 血常规 / 上午',
  `dict_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '字典值，例如 blood_test / 08:00-11:30',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序号',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '说明',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sys_dict_type_code`(`dict_type` ASC, `dict_code` ASC) USING BTREE,
  INDEX `idx_sys_dict_type_status`(`dict_type` ASC, `status` ASC, `sort_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '统一数据字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO `sys_dict` VALUES (1, 'exam_project', 'blood_test', '血常规', 'blood_test', 1, 1, '常规血液检测项目', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (2, 'exam_project', 'urine_test', '尿常规', 'urine_test', 1, 2, '常规尿液检测项目', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (3, 'exam_project', 'blood_pressure', '血压检测', 'blood_pressure', 1, 3, '血压及心血管风险筛查', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (4, 'exam_project', 'blood_glucose', '血糖检测', 'blood_glucose', 1, 4, '糖代谢筛查项目', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (5, 'exam_project', 'ecg', '心电图', 'ecg', 1, 5, '心电图检查项目', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (6, 'exam_project', 'liver_function', '肝功能', 'liver_function', 1, 6, '肝功能检测项目', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (7, 'exam_project', 'kidney_function', '肾功能', 'kidney_function', 1, 7, '肾功能检测项目', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (8, 'exam_project', 'vision_check', '视力检查', 'vision_check', 1, 8, '视力与眼部健康检查', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (9, 'exam_time_slot', 'morning', '上午', '08:00-11:30', 1, 1, '上午体检时间段', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (10, 'exam_time_slot', 'afternoon', '下午', '13:30-17:00', 1, 2, '下午体检时间段', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (11, 'exam_time_slot', 'evening', '晚上', '18:00-20:00', 1, 3, '晚上体检时间段', '2026-08-26 11:10:11', '2026-08-26 11:10:11');
INSERT INTO `sys_dict` VALUES (12, 'exam_time_slot', 'morafter', '中午', '12:00-13:00', 1, 3, '', '2026-08-26 14:36:14', '2026-08-26 14:36:26');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `gender` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `birth_date` date NULL DEFAULT NULL,
  `height` decimal(5, 1) NULL DEFAULT NULL,
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `emergency_contact` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `member_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '普通',
  `points` int NULL DEFAULT 0,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '启用',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, '13800000000', '$2b$10$5xxJYAxX3bB35VkjlRAuauILyrcKEUXJINVQXrWPYl6vhfZlIiy46', '系统管理员', '男', '1985-05-15', 178.0, NULL, NULL, '铂金', 99999, '启用', 'ADMIN', '2026-08-18 13:40:12', '2026-08-18 13:40:12', 0);
INSERT INTO `user` VALUES (2, '13800138000', '$2b$10$La.Q.aZ.SUB5Ej3neFdzGOUYLva/QuO7sALyOPaBCxyYkro9Cpzjm', '张三', '女', '1958-05-12', 175.0, 'https://example.com/avatar.jpg', '13800138000', '普通', 300, '启用', 'MEMBER', '2026-08-18 13:40:12', '2026-08-25 13:55:54', 0);
INSERT INTO `user` VALUES (3, '13900001111', '$2b$10$La.Q.aZ.SUB5Ej3neFdzGOUYLva/QuO7sALyOPaBCxyYkro9Cpzjm', '李秀英', '女', '1962-03-15', 162.0, NULL, '13900002222', '黄金', 800, '启用', 'MEMBER', '2026-08-20 09:00:00', '2026-08-25 10:00:00', 0);
INSERT INTO `user` VALUES (4, '13700002222', '$2b$10$La.Q.aZ.SUB5Ej3neFdzGOUYLva/QuO7sALyOPaBCxyYkro9Cpzjm', '王建国', '男', '1955-07-20', 170.0, NULL, '13700003333', '白银', 1500, '启用', 'MEMBER', '2026-08-15 10:00:00', '2026-08-26 10:00:00', 0);
INSERT INTO `user` VALUES (5, '13600003333', '$2b$10$La.Q.aZ.SUB5Ej3neFdzGOUYLva/QuO7sALyOPaBCxyYkro9Cpzjm', '张美玲', '女', '1965-11-08', 158.0, NULL, '13600004444', '普通', 600, '启用', 'MEMBER', '2026-08-22 14:00:00', '2026-08-22 14:00:00', 0);
INSERT INTO `user` VALUES (6, '13500004444', '$2b$10$La.Q.aZ.SUB5Ej3neFdzGOUYLva/QuO7sALyOPaBCxyYkro9Cpzjm', '刘德海', '男', '1960-01-25', 173.0, NULL, '13500005555', '黄金', 2200, '启用', 'MEMBER', '2026-08-10 11:00:00', '2026-08-18 10:00:00', 0);
INSERT INTO `user` VALUES (7, '13400005555', '$2b$10$La.Q.aZ.SUB5Ej3neFdzGOUYLva/QuO7sALyOPaBCxyYkro9Cpzjm', '陈桂芳', '女', '1958-09-12', 160.0, NULL, '13400006666', '普通', 350, '启用', 'MEMBER', '2026-08-12 16:00:00', '2026-08-16 09:00:00', 0);
INSERT INTO `user` VALUES (8, '13300006666', '$2b$10$La.Q.aZ.SUB5Ej3neFdzGOUYLva/QuO7sALyOPaBCxyYkro9Cpzjm', '赵志明', '男', '1963-06-30', 175.0, NULL, '13300007777', '白银', 1800, '启用', 'MEMBER', '2026-07-10 09:00:00', '2026-08-28 10:00:00', 0);

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联 ID',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `role_id` bigint NOT NULL COMMENT '角色 ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_role`(`user_id` ASC, `role_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户角色关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (1, 1, 1, '2026-08-18 13:40:12');
INSERT INTO `user_role` VALUES (2, 2, 2, '2026-08-18 13:40:12');
INSERT INTO `user_role` VALUES (3, 3, 2, '2026-08-20 09:00:00');
INSERT INTO `user_role` VALUES (4, 4, 2, '2026-08-15 10:00:00');
INSERT INTO `user_role` VALUES (5, 5, 2, '2026-08-22 14:00:00');
INSERT INTO `user_role` VALUES (6, 6, 2, '2026-08-10 11:00:00');
INSERT INTO `user_role` VALUES (7, 7, 2, '2026-08-12 16:00:00');
INSERT INTO `user_role` VALUES (8, 8, 2, '2026-07-10 09:00:00');

SET FOREIGN_KEY_CHECKS = 1;
