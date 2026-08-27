package com.example.eldercare.admin.service;

import com.example.eldercare.admin.dto.MessageBatchSendDTO;
import com.example.eldercare.admin.dto.MessageQueryDTO;
import com.example.eldercare.admin.dto.MessageSendDTO;
import com.example.eldercare.admin.vo.MessageAdminVO;
import com.example.eldercare.core.common.PageResult;

/**
 * 消息管理模块
 * */
public interface MessageAdminService {

    PageResult<MessageAdminVO> page(MessageQueryDTO query);

    void send(MessageSendDTO dto);

    void batchSend(MessageBatchSendDTO dto);
}