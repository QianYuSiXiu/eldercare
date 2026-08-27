package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 消息推送管理模块
 * 单用户推送消息发送DTO
 * */
@Data
public class MessageSendDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    @NotNull(message = "接收用户ID不能为空")
    private Long userId;

    @NotBlank(message = "消息标题不能为空")
    private String title;

    @NotBlank(message = "消息内容不能为空")
    private String content;

    private String type; // 预约提醒/活动通知/系统公告/健康建议
}
