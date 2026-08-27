package com.example.eldercare.ai.controller;

import com.example.eldercare.ai.model.AIAssessmentResultDTO;
import com.example.eldercare.ai.service.AIAssessmentService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * AI 评测分析接口（会员端）
 */
@RestController
@RequestMapping("/api/member/ai/assessment")
@RequiredArgsConstructor
@RequireRole({RoleEnum.MEMBER, RoleEnum.ADMIN})
public class AIAssessmentController {

    private final AIAssessmentService aiAssessmentService;

    /** 对指定评测结果执行 AI 评分与建议生成 */
    @PostMapping("/{assessmentId}/analyze")
    public Result<AIAssessmentResultDTO> analyze(@PathVariable Long assessmentId) {
        return Result.success(aiAssessmentService.analyze(assessmentId));
    }
}
