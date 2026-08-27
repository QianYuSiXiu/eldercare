package com.example.eldercare.ai.memory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * AI 上下文记忆（基于 Redis）
 * <p>
 * 用 Redis List 保存某个会话最近 N 轮对话，解决「普通聊天无上下文」的问题。
 * 记忆与数据库持久化互为补充：Redis 负责高频上下文拼接，MySQL 负责历史留痕。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class AiChatMemory {

    private final RedisTemplate<String, Object> redisTemplate;

    /** 每个会话最多保留的历史消息条数（最近 N 条） */
    private static final int MAX_HISTORY = 20;

    /** 记忆过期时间（天），避免 Redis 无限膨胀 */
    private static final long EXPIRE_DAYS = 7;

    /** 单条历史消息（role + content），随 Redis JSON 序列化器存储 */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HistoryEntry {
        private String role;
        private String content;
    }

    private String key(Long sessionId) {
        return "ai:conversation:" + sessionId;
    }

    /**
     * 追加一条消息到会话上下文末尾。
     *
     * @param sessionId 会话 ID
     * @param role      user / assistant
     * @param content   消息内容
     */
    public void append(Long sessionId, String role, String content) {
        String k = key(sessionId);
        redisTemplate.opsForList().rightPush(k, new HistoryEntry(role, content));
        // 裁剪：只保留最近 MAX_HISTORY 条，避免无限增长
        redisTemplate.opsForList().trim(k, -MAX_HISTORY, -1);
        redisTemplate.expire(k, EXPIRE_DAYS, TimeUnit.DAYS);
    }

    /**
     * 读取会话最近的上下文消息列表（旧 → 新）。
     * <p>
     * 兼容两种反序列化结果：直接得到 HistoryEntry，或得到 Map（缺少类型信息时）。
     * </p>
     */
    public List<HistoryEntry> history(Long sessionId) {
        List<Object> raw = redisTemplate.opsForList().range(key(sessionId), 0, -1);
        List<HistoryEntry> result = new ArrayList<>();
        if (raw != null) {
            for (Object o : raw) {
                if (o instanceof HistoryEntry entry) {
                    result.add(entry);
                } else if (o instanceof java.util.Map<?, ?> map) {
                    Object role = map.get("role");
                    Object content = map.get("content");
                    if (content != null) {
                        result.add(new HistoryEntry(
                                role == null ? "user" : String.valueOf(role),
                                String.valueOf(content)
                        ));
                    }
                }
            }
        }
        return result;
    }

    /**
     * 清空会话上下文（删除会话时调用）。
     */
    public void clear(Long sessionId) {
        redisTemplate.delete(key(sessionId));
    }
}
