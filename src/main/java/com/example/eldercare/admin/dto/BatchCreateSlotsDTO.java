package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 批量生成时段请求 DTO
 */
@Data
public class BatchCreateSlotsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "套餐 ID 不能为空")
    private Long packageId;

    @NotNull(message = "预约日期不能为空")
    private LocalDate appointDate;

    @NotEmpty(message = "时段列表不能为空")
    private List<String> timeRanges; // 例如: ["08:00-09:00", "09:00-10:00"]

    @NotNull(message = "每时段名额上限不能为空")
    @Min(value = 1, message = "名额上限必须大于 0")
    private Integer capacity;
}