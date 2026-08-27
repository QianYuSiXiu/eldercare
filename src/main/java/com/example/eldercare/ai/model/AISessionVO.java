package com.example.eldercare.ai.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 会话列表返回对象（对齐前端字段约定）
 */
@Data
public class AISessionVO {
    private Long id;
    private String title;
    private LocalDateTime updatedAt;

    public static AISessionVO from(com.example.eldercare.entity.AiConversationSession session) {
        AISessionVO vo = new AISessionVO();
        vo.setId(session.getId());
        vo.setTitle(session.getSessionName());
        vo.setUpdatedAt(session.getUpdateTime());
        return vo;
    }
}
