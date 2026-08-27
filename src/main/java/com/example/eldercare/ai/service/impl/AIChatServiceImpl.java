package com.example.eldercare.ai.service.impl;

import com.example.eldercare.ai.exception.AiServiceException;
import com.example.eldercare.ai.memory.AiChatMemory;
import com.example.eldercare.ai.model.AIChatRequest;
import com.example.eldercare.ai.model.AIChatResponse;
import com.example.eldercare.ai.prompt.ChatPrompt;
import com.example.eldercare.ai.service.AIChatService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.entity.AiConversationMessage;
import com.example.eldercare.entity.AiConversationSession;
import com.example.eldercare.mapper.AiConversationMessageMapper;
import com.example.eldercare.mapper.AiConversationSessionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 聊天业务实现
 * <p>
 * 上下文拼接策略：优先读 Redis 最近上下文（未过期时），
 * 否则回退到 MySQL 中的历史消息，保证服务重启后上下文仍可用。
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIChatServiceImpl implements AIChatService {

    private final ChatClient chatClient;
    private final AiChatMemory aiChatMemory;
    private final AiConversationSessionMapper sessionMapper;
    private final AiConversationMessageMapper messageMapper;

    @Override
    public AiConversationSession createSession() {
        Long userId = requireUserId();
        AiConversationSession session = new AiConversationSession();
        session.setUserId(userId);
        session.setSessionName("新对话");
        int rows = sessionMapper.insert(session);
        if (rows != 1) {
            throw new AiServiceException(ResultCode.INTERNAL_SERVER_ERROR, "会话创建失败");
        }
        return session;
    }

    @Override
    public List<AiConversationSession> listSessions() {
        Long userId = requireUserId();
        return sessionMapper.selectByUserId(userId);
    }

    @Override
    public void deleteSession(Long sessionId) {
        Long userId = requireUserId();
        if (sessionId == null) {
            throw new AiServiceException(ResultCode.BAD_REQUEST, "会话 ID 不能为空");
        }
        // 仅删除自己的会话（Mapper 内带 user_id 条件，天然防越权）
        int rows = sessionMapper.softDelete(sessionId, userId);
        if (rows != 1) {
            throw new AiServiceException(ResultCode.NOT_FOUND, "会话不存在或无权删除");
        }
        messageMapper.softDeleteBySessionId(sessionId);
        aiChatMemory.clear(sessionId);
    }

    @Override
    public List<AiConversationMessage> listMessages(Long sessionId) {
        Long userId = requireUserId();
        if (sessionId == null) {
            throw new AiServiceException(ResultCode.BAD_REQUEST, "会话 ID 不能为空");
        }
        AiConversationSession session = sessionMapper.selectById(sessionId);
        if (session == null || !userId.equals(session.getUserId())) {
            throw new AiServiceException(ResultCode.NOT_FOUND, "会话不存在或无权访问");
        }
        return messageMapper.selectBySessionId(sessionId);
    }

    @Override
    public AIChatResponse chat(AIChatRequest request) {
        Long userId = requireUserId();
        Long sessionId = resolveSessionId(request, userId);

        // 1. 拼接上下文消息
        List<Message> messages = buildMessages(sessionId, request.getContent());

        // 2. 调用模型（同步）
        String answer;
        try {
            answer = chatClient.prompt().messages(messages).call().content();
        } catch (Exception e) {
            log.error("AI 模型调用失败: {}", e.getMessage(), e);
            throw new AiServiceException(ResultCode.INTERNAL_SERVER_ERROR, "AI 服务暂时不可用，请稍后再试");
        }

        // 3. 持久化 + 记忆
        saveTurn(userId, sessionId, request.getContent(), answer);

        return AIChatResponse.builder()
                .sessionId(sessionId)
                .content(answer)
                .build();
    }

    @Override
    public Flux<String> chatStream(AIChatRequest request) {
        Long userId = requireUserId();
        Long sessionId = resolveSessionId(request, userId);

        // 先构建上下文（内部已包含当前提问）
        List<Message> messages = buildMessages(sessionId, request.getContent());

        // 立即落库 + 记忆当前用户提问
        saveMessage(userId, sessionId, "USER", request.getContent());
        aiChatMemory.append(sessionId, "user", request.getContent());

        // 用 StringBuilder 累积流式片段，在流正常结束时保存完整 AI 回答
        StringBuilder answerBuilder = new StringBuilder();
        return chatClient.prompt()
                .messages(messages)
                .stream()
                .content()
                .doOnNext(answerBuilder::append)
                .doOnComplete(() -> {
                    String answer = answerBuilder.toString();
                    if (StringUtils.hasText(answer)) {
                        saveMessage(userId, sessionId, "ASSISTANT", answer);
                        aiChatMemory.append(sessionId, "assistant", answer);
                    }
                })
                .onErrorResume(e -> {
                    log.error("AI 流式调用失败: {}", e.getMessage(), e);
                    return Flux.just("【AI 服务暂时不可用，请稍后再试】");
                });
    }

    // ==================== 私有辅助 ====================

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new AiServiceException(ResultCode.UNAUTHORIZED, "未登录或登录已过期");
        }
        return userId;
    }

    /** 解析会话：请求带 sessionId 则校验归属，否则新建会话 */
    private Long resolveSessionId(AIChatRequest request, Long userId) {
        Long sessionId = request.getSessionId();
        if (sessionId == null) {
            AiConversationSession created = createSession();
            return created.getId();
        }
        AiConversationSession session = sessionMapper.selectById(sessionId);
        if (session == null || !userId.equals(session.getUserId())) {
            throw new AiServiceException(ResultCode.NOT_FOUND, "会话不存在或无权访问");
        }
        return sessionId;
    }

    /** 组装上下文消息（System + 历史 + 当前提问） */
    private List<Message> buildMessages(Long sessionId, String content) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(ChatPrompt.buildSystemPrompt()));

        // 优先 Redis 记忆，回退 MySQL 历史
        List<AiChatMemory.HistoryEntry> memory = aiChatMemory.history(sessionId);
        if (!memory.isEmpty()) {
            for (AiChatMemory.HistoryEntry entry : memory) {
                messages.add(toMessage(entry.getRole(), entry.getContent()));
            }
        } else {
            List<AiConversationMessage> history = messageMapper.selectBySessionId(sessionId);
            for (AiConversationMessage m : history) {
                messages.add(toMessage(m.getRole(), m.getMessage()));
            }
        }

        messages.add(new UserMessage(content));
        return messages;
    }

    private Message toMessage(String role, String content) {
        if ("ASSISTANT".equalsIgnoreCase(role) || "assistant".equalsIgnoreCase(role)) {
            return new AssistantMessage(content);
        }
        return new UserMessage(content);
    }

    /** 保存一轮问答：写 MySQL + 写 Redis 记忆 */
    private void saveTurn(Long userId, Long sessionId, String question, String answer) {
        saveMessage(userId, sessionId, "USER", question);
        if (StringUtils.hasText(answer)) {
            saveMessage(userId, sessionId, "ASSISTANT", answer);
        }
        aiChatMemory.append(sessionId, "user", question);
        if (StringUtils.hasText(answer)) {
            aiChatMemory.append(sessionId, "assistant", answer);
        }
    }

    private void saveMessage(Long userId, Long sessionId, String role, String content) {
        AiConversationMessage message = new AiConversationMessage();
        message.setSessionId(sessionId);
        message.setUserId(userId);
        message.setRole(role);
        message.setMessage(content);
        messageMapper.insert(message);
    }
}
