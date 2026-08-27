package com.example.eldercare.core.exception;

import com.example.eldercare.core.enums.ResultCode;
import lombok.Getter;

/**
 * 自定义业务异常
 * 用于在业务规则校验失败时主动中断当前执行链路并触发事务回滚
 * */
@Getter
public class BusinessException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    // 业务错误码
    private final Integer code;
    public BusinessException(String message){
        super(message);
        this.code = ResultCode.BAD_REQUEST.getCode();
    }
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
    public BusinessException(ResultCode resultCode, String customMessage) {
        super(customMessage);
        this.code = resultCode.getCode();
    }

}
