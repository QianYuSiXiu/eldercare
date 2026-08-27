package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 消息推送管理模块
 * 批量用户推送 DTO
 */
@Data
public class MessageBatchSendDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "接收用户列表不能为空")
    private List<Long> userIds;

    @NotBlank(message = "消息标题不能为空")
    private String title;

    @NotBlank(message = "消息内容不能为空")
    private String content;

    private String type;
}