package com.example.eldercare.ai.controller;

import com.example.eldercare.ai.model.AIChatRequest;
import com.example.eldercare.ai.model.AIChatResponse;
import com.example.eldercare.ai.model.AIMessageVO;
import com.example.eldercare.ai.model.AISessionVO;
import com.example.eldercare.ai.service.AIChatService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 聊天会话接口（会员端）
 * <p>
 * 路径对齐前端约定：/api/member/chat/**
 * </p>
 */
@RestController
@RequestMapping("/api/member/chat")
@RequiredArgsConstructor
@RequireRole({RoleEnum.MEMBER, RoleEnum.ADMIN})
public class AIChatController {

    private final AIChatService aiChatService;

    /** 新建会话 */
    @PostMapping("/sessions")
    public Result<AISessionVO> createSession() {
        return Result.success(
                AISessionVO.from(aiChatService.createSession())
        );
    }

    /** 会话列表 */
    @GetMapping("/sessions")
    public Result<List<AISessionVO>> listSessions() {
        return Result.success(
                aiChatService.listSessions().stream()
                        .map(AISessionVO::from)
                        .toList()
        );
    }

    /** 删除会话 */
    @DeleteMapping("/sessions/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        aiChatService.deleteSession(id);
        return Result.success();
    }

    /** 查询会话历史消息 */
    @GetMapping("/sessions/{id}/messages")
    public Result<List<AIMessageVO>> listMessages(@PathVariable Long id) {
        return Result.success(
                aiChatService.listMessages(id).stream()
                        .map(AIMessageVO::from)
                        .toList()
        );
    }

    /** 同步问答 */
    @PostMapping("/messages")
    public Result<AIChatResponse> chat(@Valid @RequestBody AIChatRequest request) {
        return Result.success(aiChatService.chat(request));
    }
}
