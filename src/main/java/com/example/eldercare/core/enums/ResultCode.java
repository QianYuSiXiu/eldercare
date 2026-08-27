package com.example.eldercare.core.enums;

import lombok.Getter;


/**
 * 核心设计点：
 * 分类明确：分为通用http码和业务细分错误码
 * 前后端解耦：前端根据code即可做精确的分支处理
 * */
// 状态码枚举
@Getter
public enum ResultCode {

    /* ================= 通用 HTTP 标准状态码 ================= */
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权访问该资源"),
    NOT_FOUND(404, "请求的资源不存在"),
    CONFLICT(409, "业务冲突（如数据已存在或状态不允许）"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),
    INTERNAL_SERVER_ERROR(500, "系统内部繁忙，请稍后再试"),

    /* ================= 业务细分错误码（1000~5000） ================= */
    // 用户与认证模块 (1001-1999)
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_ALREADY_EXIST(1002, "该手机号已被注册"),
    PASSWORD_ERROR(1003, "密码错误"),
    SMS_CODE_ERROR(1004, "短信验证码错误或已失效"),
    USER_DISABLED(1005, "该账号已被禁用，请联系管理员"), // <-- 补充此项

    // 体检预约模块 (2001-2999)
    POINTS_NOT_ENOUGH(2001, "积分不足，无法预约"),
    SLOT_FULL(2002, "该时段预约名额已满"),
    APPOINTMENT_CANNOT_CANCEL(2003, "该预约状态不可取消"),

    // 社区活动模块 (3001-3999)
    ACTIVITY_FULL(3001, "该活动报名人数已达上限"),
    ACTIVITY_ALREADY_JOINED(3002, "您已报名该活动，请勿重复报名"),
    ACTIVITY_NOT_STARTED(3003, "活动尚未开始，无法签到");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
