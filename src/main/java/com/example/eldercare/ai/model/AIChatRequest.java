package com.example.eldercare.ai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI 聊天请求体
 */
@Data
public class AIChatRequest {
    /** 会话 ID（首次对话可为空，由服务端自动创建会话） */
    private Long sessionId;

    /** 用户提问内容 */
    @NotBlank(message = "提问内容不能为空")
    private String content;
}
