-- ========================================================
-- AI 智能养老社区管理系统 - 初始化基础数据 (DML)
-- ========================================================

USE eldercare;

-- 1. 系统参数初始化
INSERT INTO `sys_config` (`config_key`, `config_value`, `description`) VALUES
('ai_chat_system_prompt', '你是一位专业的社区养老健康顾问，请用亲切、严谨、易懂的语言回答老年人的健康问题。', 'AI 对话系统提示词'),
('register_bonus_points', '100', '新用户注册赠送积分'),
('checkin_bonus_points', '50', '社区活动签到赠送积分'),
('assessment_bonus_points', '20', '完成健康评测赠送积分'),
('health_assessment_min_score', '60', '健康评测及格基准分'),
('access_token_expire_hours', '2', 'Access Token 有效期（小时）'),
('refresh_token_expire_days', '7', 'Refresh Token 有效期（天）')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`);

-- 2. RBAC 角色初始化
INSERT INTO `role` (`id`, `role_code`, `role_name`, `description`, `status`) VALUES
(1, 'ADMIN', '系统管理员', '具有社区后台全量管理权限', 1),
(2, 'MEMBER', '社区会员', '具有移动端所有会员功能权限', 1)
ON DUPLICATE KEY UPDATE `role_name` = VALUES(`role_name`);

-- 3. 基础用户初始化（BCrypt 加密密码）
-- 管理员：13800000000 / Admin@123456
-- 测试会员：13800138000 / Test@123456
INSERT INTO `user` (`id`, `phone`, `password`, `real_name`, `gender`, `birth_date`, `height`, `member_level`, `points`, `status`, `role`) VALUES
(1, '13800000000', '$2b$10$5xxJYAxX3bB35VkjlRAuauILyrcKEUXJINVQXrWPYl6vhfZlIiy46', '系统管理员', '男', '1985-05-15', 178.0, '铂金', 99999, '启用', 'ADMIN'),
(2, '13800138000', '$2b$10$La.Q.aZ.SUB5Ej3neFdzGOUYLva/QuO7sALyOPaBCxyYkro9Cpzjm', '测试会员', '女', '1955-08-20', 162.0, '普通', 1000, '启用', 'MEMBER')
ON DUPLICATE KEY UPDATE `real_name` = VALUES(`real_name`);

-- 关联用户与角色
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2)
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- 4. 示例健康评测问卷初始化
INSERT INTO `questionnaire` (`id`, `title`, `description`, `status`, `total_score`, `pass_score`, `grade_rules`) VALUES
(1, '基础健康状况调查问卷', '通过基础生活习惯与指标了解您的身体状态', '已发布', 20, 60,
 '[{"min":90,"label":"优秀","description":"整体健康状况良好，请继续保持"},{"min":80,"label":"良好","description":"整体状况较好，个别生活习惯需注意优化"},{"min":60,"label":"及格","description":"整体状况一般，建议加强日常健康管理"},{"min":0,"label":"需关注","description":"健康风险偏高，建议预约专业体检或线下就诊"}]')
ON DUPLICATE KEY UPDATE `title` = VALUES(`title`);

INSERT INTO `question` (`id`, `questionnaire_id`, `content`, `type`, `score_mode`, `options`, `max_score`, `sort_order`) VALUES
(1, 1, '您的年龄段是？', '单选', '非计分', '[{"text":"18-30岁","meaning":"青壮年人群，身体机能良好"},{"text":"31-45岁","meaning":"中年人群，机能开始缓慢下降"},{"text":"46-60岁","meaning":"中老年人群，慢病风险逐渐上升"},{"text":"60岁以上","meaning":"老年人群，慢病风险相对较高"}]', 0, 1),
(2, 1, '您的睡眠质量如何？', '单选', '计分', '[{"text":"很好，每天睡 7-8 小时","meaning":"睡眠充足，质量良好","score":10},{"text":"一般，偶尔失眠","meaning":"睡眠基本正常，偶有波动","score":6},{"text":"较差，经常失眠","meaning":"存在睡眠障碍，需引起关注","score":3},{"text":"非常差，严重影响生活","meaning":"严重睡眠障碍，建议就医","score":1}]', 10, 2),
(3, 1, '您每周运动几次？', '单选', '计分', '[{"text":"几乎不运动","meaning":"缺乏运动，体能下降风险高","score":1},{"text":"1-2 次","meaning":"运动量偏少，建议增加","score":4},{"text":"3-4 次","meaning":"运动量适中，习惯良好","score":8},{"text":"5 次以上","meaning":"运动频繁，习惯优良","score":10}]', 10, 3),
(4, 1, '请简要描述您近期的身体不适或关注重点', '文本', '非计分', NULL, 10, 4)
ON DUPLICATE KEY UPDATE `content` = VALUES(`content`);

-- 5. 示例体检套餐初始化
INSERT INTO `appointment_package` (`id`, `name`, `description`, `price`, `suitable_people`, `items`, `status`) VALUES
(1, '基础体检套餐', '适合健康人群的基础体检，包含常规血常规、心电图等检查', 500, '所有人群',
 '["血常规", "尿常规", "肝功能", "肾功能", "心电图", "胸部 X 光"]', '启用'),
(2, '中老年心脑专项套餐', '针对中老年人深度排查心脑血管健康', 1000, '45 岁以上人群',
 '["基础套餐全部项目", "肿瘤标志物", "颈动脉彩超", "骨密度检测", "甲状腺功能"]', '启用'),
(3, '女性专属关爱套餐', '针对女性健康特点设计的深度筛查', 800, '女性人群',
 '["基础套餐全部项目", "妇科检查", "乳腺彩超", "HPV 检测", "TCT 检查"]', '启用')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);