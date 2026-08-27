package com.example.eldercare.ai.service;

/**
 * AI 智能提醒业务接口
 * <p>
 * 检测用户最新健康指标是否异常，若异常则调用 AI 生成提醒内容，
 * 并联动消息系统发送站内消息、写入健康指导。
 * </p>
 */
public interface AIWarningService {

    /**
     * 对指定用户执行一次健康指标异常检测与 AI 提醒。
     *
     * @param userId 用户 ID
     * @return 是否触发了异常提醒
     */
    boolean checkAndWarn(Long userId);

    /** 对所有会员执行健康指标异常检测与 AI 提醒（定时任务入口） */
    void checkAndWarnAll();
}
