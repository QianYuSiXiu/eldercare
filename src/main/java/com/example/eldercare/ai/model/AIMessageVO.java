package com.example.eldercare.ai.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 会话消息返回对象（对齐前端字段约定）
 * <p>role 统一转小写（user / assistant），便于前端做气泡左右对齐判断。</p>
 */
@Data
public class AIMessageVO {
    private Long id;
    private String role;
    private String content;
    private LocalDateTime createdAt;

    public static AIMessageVO from(com.example.eldercare.entity.AiConversationMessage message) {
        AIMessageVO vo = new AIMessageVO();
        vo.setId(message.getId());
        vo.setRole(message.getRole() == null ? "user" : message.getRole().toLowerCase());
        vo.setContent(message.getMessage());
        vo.setCreatedAt(message.getCreateTime());
        return vo;
    }
}
