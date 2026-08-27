package com.example.eldercare.mapper;

import com.example.eldercare.entity.AiConversationMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI 对话消息持久层接口
 * */
@Mapper
public interface AiConversationMessageMapper {

    /** 根据主键查询未删除的消息 */
    AiConversationMessage selectById(@Param("id") Long id);

    /** 新增消息（返回自增主键） */
    int insert(AiConversationMessage message);

    /** 查询某个会话下的全部消息（按时间正序） */
    List<AiConversationMessage> selectBySessionId(@Param("sessionId") Long sessionId);

    /** 逻辑删除某个会话下的全部消息 */
    int softDeleteBySessionId(@Param("sessionId") Long sessionId);
}
