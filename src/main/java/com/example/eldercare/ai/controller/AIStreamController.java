package com.example.eldercare.ai.controller;

import com.example.eldercare.ai.model.AIChatRequest;
import com.example.eldercare.ai.service.AIChatService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.enums.RoleEnum;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * AI 流式对话接口（SSE）
 * <p>
 * 返回 Flux&lt;String&gt;，配合 produces = TEXT_EVENT_STREAM_VALUE，
 * 让前端通过 EventSource / fetch 流式逐字渲染。
 * </p>
 */
@RestController
@RequestMapping("/api/member/chat")
@RequiredArgsConstructor
@RequireRole({RoleEnum.MEMBER, RoleEnum.ADMIN})
public class AIStreamController {

    private final AIChatService aiChatService;

    /** SSE 流式问答 */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody AIChatRequest request) {
        return aiChatService.chatStream(request);
    }
}
