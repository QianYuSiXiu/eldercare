package com.example.eldercare.ai.service;

import com.example.eldercare.ai.model.AIAssessmentResultDTO;

/**
 * AI 评测分析业务接口
 */
public interface AIAssessmentService {

    /**
     * 对指定评测结果进行 AI 评分与建议生成，并回写到 assessment_result 表。
     *
     * @param assessmentId 评测结果 ID
     * @return AI 评分与建议
     */
    AIAssessmentResultDTO analyze(Long assessmentId);
}
