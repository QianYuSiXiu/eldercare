package com.example.eldercare.core.exception;

import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.ai.exception.AiServiceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.security.cert.CertPathValidatorException;
import java.util.Set;

/**
 * 全局异常处理器
 * 统一拦截controller抛出的所有异常，并封装为标准的Result响应
 * */

@Slf4j                 // 日志
@RestControllerAdvice  // 拦截所有异常
public class GlobalException {
    // 1. 拦截业务自定义异常（BusinessException）
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.error("触发业务异常：code = {}, message = {}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    // 1.1 拦截 AI 服务自定义异常（AiServiceException）
    @ExceptionHandler(AiServiceException.class)
    public Result<Void> handleAiServiceException(AiServiceException e) {
        log.error("触发 AI 服务异常：code = {}, message = {}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    // 2. 拦截@Valid/ @Validated 针对请求体 @RequestBody 的校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void>
    handleMethodArgumentNotValidException(MethodArgumentNotValidException e){
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = (fieldError != null) ?
                fieldError.getDefaultMessage() : ResultCode.BAD_REQUEST.getMessage();
        log.warn("请求体参数校验未通过：{}",message);
        return Result.error(ResultCode.BAD_REQUEST. getCode(), message);
    }

    // 3. 拦截表单绑定校验异常（BindException）
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e){
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = (fieldError != null) ?
                fieldError.getDefaultMessage() : ResultCode.BAD_REQUEST.getMessage();
        log.warn("表单参数校验未通过：{}",message);
        return Result.error(ResultCode.BAD_REQUEST. getCode(), message);
    }

    // 4.  拦截单个参数校验异常（@RequestParam / @PathVariable 上的 ConstraintViolationException）
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e){
        Set<ConstraintViolation<?>> violations =
                e.getConstraintViolations();
        String message = violations.isEmpty()?
                ResultCode.BAD_REQUEST.getMessage():
                violations.iterator().next().getMessage();
        log.warn("路径参数校验未通过：{}",message);
        return Result.error(ResultCode.BAD_REQUEST.getCode(), message);
    }

    // 5. 兜底处理所有未预料的系统未知异常
     @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e){
         // 关键点：未知异常必须打印完整的 ERROR 日志与异常堆栈，便于排查 Bug
        log.error("触发系统未知异常 :",e);
        return Result.error(ResultCode.INTERNAL_SERVER_ERROR);
    }
}
