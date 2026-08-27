package com.example.eldercare.ai.prompt;

import java.util.Map;

/**
 * 趋势 / 评测分析 Prompt 体系
 * <p>
 * 职责：把结构化的指标趋势或评测得分组织成提示词，
 * 让 AI 输出「变化趋势、可能原因、建议措施」。
 * </p>
 */
public final class AnalysisPrompt {

    /** 健康趋势分析的固定角色 */
    public static final String TREND_ROLE =
            "你是一名老年健康数据分析师。请根据下面提供的健康指标统计，解释指标变化趋势并给出建议。";

    /** 趋势分析输出结构 */
    public static final String TREND_OUTPUT_FORMAT =
            "请按以下结构输出（中文，分点，200 字以内）：\n" +
            "1. 各指标的变化趋势\n" +
            "2. 可能的原因\n" +
            "3. 建议的改善或监测措施";

    /**
     * 根据趋势统计构造提示词。
     *
     * @param trendText 已经格式化为文本的趋势数据（指标名 + 平均值/最大/最小）
     */
    public static String buildTrendPrompt(String trendText) {
        return TREND_ROLE + "\n\n" +
                "【近六个月健康指标统计】\n" + trendText + "\n\n" +
                TREND_OUTPUT_FORMAT;
    }

    /**
     * 把趋势统计的原始数据格式化为可读文本。
     * @param indicatorName 指标显示名，如 "收缩压"
     * @param stats 该指标的平均/最大/最小值（key: average / max / min）
     */
    public static String formatIndicator(String indicatorName, Map<String, Object> stats) {
        if (stats == null || stats.isEmpty()) {
            return null;
        }
        return indicatorName + "：平均 " + stats.get("average")
                + "，最高 " + stats.get("max")
                + "，最低 " + stats.get("min");
    }

    /** 评测分析的固定角色与输出结构 */
    public static final String ASSESSMENT_ROLE =
            "你是一名老年健康评测专家。下面是一份健康评测问卷的作答情况与规则评分。";

    public static final String ASSESSMENT_OUTPUT_FORMAT =
            "请完成两件事，并以严格的 JSON 返回（不要输出多余文字）：\n" +
            "1. 结合用户作答情况，给出一个 0-100 的 AI 评分；\n" +
            "2. 给出 150 字以内的个性化健康建议。\n" +
            "返回格式固定为：{\"aiScore\": 数字, \"aiSuggestion\": \"建议内容\"}";

    /**
     * 根据评测作答构造提示词。
     * @param answersJson 评测答案快照 JSON
     * @param ruleScore    规则评分
     */
    public static String buildAssessmentPrompt(String answersJson, Integer ruleScore) {
        return ASSESSMENT_ROLE + "\n\n" +
                "【用户作答情况】\n" + answersJson + "\n" +
                "【规则评分（百分制）】" + (ruleScore == null ? "无" : ruleScore) + "\n\n" +
                ASSESSMENT_OUTPUT_FORMAT;
    }

    private AnalysisPrompt() {
    }
}
