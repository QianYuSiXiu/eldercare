package com.example.eldercare.ai.exception;

import com.example.eldercare.core.enums.ResultCode;
import lombok.Getter;

/**
 * AI 服务专用业务异常
 * <p>
 * 用于在 AI 调用链路中主动中断执行（如模型调用失败、上下文异常），
 * 与业务层 BusinessException 语义一致，但归属 AI 模块，便于单独归类与日志追踪。
 * </p>
 */
@Getter
public class AiServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final Integer code;

    public AiServiceException(String message) {
        super(message);
        this.code = ResultCode.INTERNAL_SERVER_ERROR.getCode();
    }

    public AiServiceException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public AiServiceException(ResultCode resultCode, String customMessage) {
        super(customMessage);
        this.code = resultCode.getCode();
    }
}
