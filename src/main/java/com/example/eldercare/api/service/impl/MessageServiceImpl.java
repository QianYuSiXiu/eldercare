package com.example.eldercare.api.service.impl;

import com.example.eldercare.api.service.MessageService;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.Message;
import com.example.eldercare.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 站内消息服务实现
 */
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;

    @Override
    public void send(Long userId, String title, String content, String type) {
        if (userId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "接收用户不能为空");
        }
        Message message = new Message();
        message.setUserId(userId);
        message.setTitle(title);
        message.setContent(content);
        message.setType(type);
        int rows = messageMapper.insert(message);
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "消息发送失败");
        }
    }
}
