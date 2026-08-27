package com.example.eldercare.ai.service;

import com.example.eldercare.ai.model.AIChatRequest;
import com.example.eldercare.ai.model.AIChatResponse;
import com.example.eldercare.entity.AiConversationMessage;
import com.example.eldercare.entity.AiConversationSession;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * AI 聊天业务接口
 * <p>
 * 覆盖：会话管理（创建/列表/删除）、历史消息查询、
 * 同步问答、SSE 流式问答。
 * </p>
 */
public interface AIChatService {

    /** 创建会话 */
    AiConversationSession createSession();

    /** 查询当前用户的会话列表 */
    List<AiConversationSession> listSessions();

    /** 删除会话（软删除会话 + 清空 Redis 上下文） */
    void deleteSession(Long sessionId);

    /** 查询某个会话下的历史消息（校验会话归属） */
    List<AiConversationMessage> listMessages(Long sessionId);

    /** 同步问答（普通聊天，返回完整回答） */
    AIChatResponse chat(AIChatRequest request);

    /** 流式问答（SSE，返回 Flux 逐字输出） */
    Flux<String> chatStream(AIChatRequest request);
}
