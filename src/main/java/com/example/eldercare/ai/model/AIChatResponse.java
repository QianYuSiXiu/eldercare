package com.example.eldercare.ai.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 聊天（非流式）响应体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIChatResponse {
    /** 会话 ID */
    private Long sessionId;
    /** AI 回答内容 */
    private String content;
}
