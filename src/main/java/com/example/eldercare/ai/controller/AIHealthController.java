package com.example.eldercare.ai.controller;

import com.example.eldercare.ai.model.AIHealthAdviceVO;
import com.example.eldercare.ai.model.AIAnalysisResponse;
import com.example.eldercare.ai.model.HealthProfileDTO;
import com.example.eldercare.ai.service.AIHealthService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 健康业务接口（会员端）
 */
@RestController
@RequestMapping("/api/member/ai/health")
@RequiredArgsConstructor
@RequireRole({RoleEnum.MEMBER, RoleEnum.ADMIN})
public class AIHealthController {

    private final AIHealthService aiHealthService;

    /** 查询健康画像 */
    @GetMapping("/profile")
    public Result<HealthProfileDTO> profile() {
        return Result.success(aiHealthService.buildProfile());
    }

    /** 生成健康建议 */
    @PostMapping("/advice")
    public Result<AIHealthAdviceVO> advice() {
        return Result.success(aiHealthService.generateAdvice());
    }

    /** 生成健康趋势分析 */
    @PostMapping("/trend-analysis")
    public Result<AIAnalysisResponse> trendAnalysis() {
        return Result.success(aiHealthService.analyzeTrend());
    }
}
