package com.example.eldercare.ai.service;

import com.example.eldercare.ai.model.AIHealthAdviceVO;
import com.example.eldercare.ai.model.AIAnalysisResponse;
import com.example.eldercare.ai.model.HealthProfileDTO;

/**
 * AI 健康业务接口
 */
public interface AIHealthService {

    /** 查询当前用户的健康画像（供 AI 输入或前端展示） */
    HealthProfileDTO buildProfile();

    /** 生成健康建议 */
    AIHealthAdviceVO generateAdvice();

    /** 生成健康趋势分析 */
    AIAnalysisResponse analyzeTrend();
}
