package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端新增体检预约套餐DTO
 * */
@Data
public class AppointmentPackageCreateDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 套餐名称
     */
    @NotBlank(message = "套餐名称不能为空")
    private String name;

    /**
     * 套餐封面
     */
    private String coverUrl;

    /**
     * 套餐描述
     */
    private String description;

    /**
     * 所需积分
     */
    @NotNull(message = "套餐积分不能为空")
    @DecimalMin(
            value = "0",
            inclusive = false,
            message = "套餐积分必须大于0"
    )
    private BigDecimal price;

    /**
     * 适合人群
     */
    private String suitablePeople;

    /**
     * 检查项目
     */
    private String items;

    /**
     * 状态
     */
    private String status;
}
