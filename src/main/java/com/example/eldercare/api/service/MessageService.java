package com.example.eldercare.api.service;

/**
 * 站内消息服务（通用能力）
 * <p>
 * 供会员端消息功能与 AI 智能提醒等系统内部流程复用，统一消息写入入口。
 * </p>
 */
public interface MessageService {

    /** 发送一条站内消息 */
    void send(Long userId, String title, String content, String type);
}
