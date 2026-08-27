package com.example.eldercare.ai.model;

import lombok.Data;

/**
 * AI 评测输出结构体
 * <p>
 * 用于约束模型返回严格 JSON 后反序列化：
 * {"aiScore": 数字, "aiSuggestion": "建议内容"}
 * </p>
 */
@Data
public class AIAssessmentResultDTO {
    /** AI 评分（0-100） */
    private Integer aiScore;
    /** AI 建议 */
    private String aiSuggestion;
}
