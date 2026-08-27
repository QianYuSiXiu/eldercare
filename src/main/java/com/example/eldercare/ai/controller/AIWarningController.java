package com.example.eldercare.ai.controller;

import com.example.eldercare.ai.service.AIWarningService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.RoleEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 智能提醒接口（会员端，手动触发单用户异常检测）
 */
@RestController
@RequestMapping("/api/member/ai/warning")
@RequiredArgsConstructor
@RequireRole({RoleEnum.MEMBER, RoleEnum.ADMIN})
public class AIWarningController {

    private final AIWarningService aiWarningService;

    /** 手动触发当前用户的健康指标异常检测与 AI 提醒 */
    @PostMapping
    public Result<Boolean> check() {
        boolean triggered = aiWarningService.checkAndWarn(UserContext.getUserId());
        return Result.success(triggered);
    }
}
