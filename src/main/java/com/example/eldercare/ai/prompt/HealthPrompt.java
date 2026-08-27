package com.example.eldercare.ai.prompt;

import com.example.eldercare.ai.model.HealthProfileDTO;

/**
 * 健康分析 Prompt 体系
 * <p>
 * 职责：把用户健康画像（基础信息 + 近期健康指标）组织成结构化的提示词，
 * 供 AI 生成健康情况总结、风险提示与生活建议。
 * </p>
 */
public final class HealthPrompt {

    /** 健康建议的固定角色与输出结构 */
    public static final String ADVICE_ROLE =
            "你是一名老年健康管理师。请根据下面提供的用户健康画像，输出一份通俗易懂的健康建议。";

    /** 输出结构约束 */
    public static final String ADVICE_OUTPUT_FORMAT =
            "请按以下结构输出（使用 Markdown，分点说明，控制在 300 字以内）：\n" +
            "1. 近期健康情况总结\n" +
            "2. 需要关注的风险点\n" +
            "3. 生活建议（饮食 / 运动 / 作息）\n" +
            "注意：不要下疾病诊断，不要开具药物处方；如存在明显异常指标，需温和提醒及时就医。";

    /** 根据健康画像构造「健康建议」提示词 */
    public static String buildAdvicePrompt(HealthProfileDTO profile) {
        return ADVICE_ROLE + "\n\n" +
                "【用户健康画像】\n" + formatProfile(profile) + "\n\n" +
                ADVICE_OUTPUT_FORMAT;
    }

    /**
     * 把健康画像序列化为可读文本。
     * 仅输出非空字段，避免把 null 塞给模型。
     */
    private static String formatProfile(HealthProfileDTO p) {
        StringBuilder sb = new StringBuilder();
        if (p == null) {
            return "（暂无健康画像数据）";
        }
        if (p.getName() != null) {
            sb.append("姓名：").append(p.getName()).append("\n");
        }
        if (p.getAge() != null) {
            sb.append("年龄：").append(p.getAge()).append(" 岁\n");
        }
        if (p.getGender() != null) {
            sb.append("性别：").append(p.getGender()).append("\n");
        }
        if (p.getHeight() != null) {
            sb.append("身高：").append(p.getHeight()).append(" cm\n");
        }
        if (p.getWeight() != null) {
            sb.append("体重：").append(p.getWeight()).append(" kg\n");
        }
        if (p.getBmi() != null) {
            sb.append("BMI：").append(p.getBmi()).append("\n");
        }
        if (p.getSystolic() != null || p.getDiastolic() != null) {
            sb.append("最近血压：").append(p.getSystolic()).append("/")
              .append(p.getDiastolic()).append(" mmHg\n");
        }
        if (p.getBloodSugar() != null) {
            sb.append("最近血糖：").append(p.getBloodSugar()).append(" mmol/L\n");
        }
        if (p.getHeartRate() != null) {
            sb.append("最近心率：").append(p.getHeartRate()).append(" 次/分\n");
        }
        if (p.getMemo() != null && !p.getMemo().isBlank()) {
            sb.append("备注：").append(p.getMemo()).append("\n");
        }
        return sb.toString();
    }

    private HealthPrompt() {
    }
}
