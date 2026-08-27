package com.example.eldercare.mapper;

import com.example.eldercare.entity.AiConversationSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI 会话持久层接口
 * */
@Mapper
public interface AiConversationSessionMapper {

    /** 根据主键查询未删除的会话 */
    AiConversationSession selectById(@Param("id") Long id);

    /** 新增会话（返回自增主键） */
    int insert(AiConversationSession session);

    /** 查询当前用户的所有会话（按更新时间倒序） */
    List<AiConversationSession> selectByUserId(@Param("userId") Long userId);

    /** 更新会话名称 */
    int updateSessionName(
            @Param("id") Long id,
            @Param("sessionName") String sessionName
    );

    /** 逻辑删除会话（仅允许删除自己的会话，防止越权） */
    int softDelete(
            @Param("id") Long id,
            @Param("userId") Long userId
    );
}
