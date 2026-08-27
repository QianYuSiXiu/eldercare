package com.example.eldercare.admin.dto;

import java.io.Serializable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 消息推送管理模块
 * 分页查询DTO
 * */
@Data
public class MessageQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;

    @Min(value = 1, message = "每页数量必须大于0")
    @Max(value = 100, message = "每页数量不能超过100")
    private Integer pageSize = 10;

    private Long userId;
    private Integer isRead;
}
