package com.example.eldercare.core.common;

import com.example.eldercare.core.enums.ResultCode;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 统一响应API结果包装类
 * @param <T> 数据载荷泛型类型
 * */
@Data
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer code;     // 响应业务状态码
    private String message;   // 响应提示信息
    private T data;           // 响应数据实体
    private LocalDateTime timetamp;   // 响应时间戳
    public Result(){
        this.timetamp = LocalDateTime.now();
    }
    public Result(Integer code,String message,T data){
        this.code = code;
        this.message = message;
        this.data = data;
        this.timetamp = LocalDateTime.now();
    }

    // 成功响应静态工厂方法
    /**
     * 这里分那么细是为了应对不同的业务场景
     * 1. 无返回数据的写操作（如：删除、注销、修改密码）
     * 2. 最常用的标准查询（自动附带 code=200, "操作成功"）
     * 3. 需要个性化提示的业务场景
     * */
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    // 失败响应静态工厂方法
    /**
     * 同上，适应不同的业务需求
     * */
    public static <T> Result<T> error() {
        return new Result<>(ResultCode.INTERNAL_SERVER_ERROR.getCode(), ResultCode.INTERNAL_SERVER_ERROR.getMessage(), null);
    }
    public static <T> Result<T> error(String message) {
        return new Result<>(ResultCode.INTERNAL_SERVER_ERROR.getCode(), message, null);
    }
    public static <T> Result<T> error(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }


}
