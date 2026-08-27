package com.example.eldercare.mapper;

import com.example.eldercare.entity.Message;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MessageMapper {
    Message selectById(Long id);

    /** 新增站内消息（用于 AI 提醒等系统内部发送） */
    int insert(Message message);

    /** 批量新增站内消息 */
    int insertList(List<Message> messages);
}
