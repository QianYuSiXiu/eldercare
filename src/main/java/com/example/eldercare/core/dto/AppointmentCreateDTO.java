package com.example.eldercare.core.dto;

import ch.qos.logback.core.joran.action.AppenderRefAction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

/**
 * 创建体检预约请求参数
 * 客户端只能提交： 1.体检套餐ID    2.预约时段ID
 *
 * userID，status等字段均由服务端控制
 * */

@Data
public class AppointmentCreateDTO {
    private static final long serialVersionUID = 1L;

    /** 体检套餐ID */
    @NotNull(message = "体检套餐不能为空")
    private Long packageId;

    /** 预约时段ID */
    @NotNull(message = "预约时段不能为空")
    private Long slotId;
}
