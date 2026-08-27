package com.example.eldercare.admin.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端修改体检套餐DTO
 * */
@Data
public class AppointmentPackageUpdateDTO {
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "套餐名称不能为空")
    private String name;

    private String coverUrl;

    private String description;

    @NotNull(message = "套餐积分不能为空")
    @DecimalMin(
            value = "0",
            inclusive = false,
            message = "套餐积分必须大于0"
    )
    private BigDecimal price;

    private String suitablePeople;

    private String items;

    private String status;
}
