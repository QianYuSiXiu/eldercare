package com.example.eldercare.core.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 健康记录模块
 * 新增健康记录请求参数
 * */
@Data
public class HealthRecordCreateDTO {
    private static final long serialVersionUID = 1L;

    /** 收缩压 */
    @Min(value = 50, message = "收缩压数值异常")
    @Max(value = 250, message = "收缩压数值异常")
    private Integer systolic;

    /** 舒张压 */
    @Min(value = 30, message = "舒张压数值异常")
    @Max(value = 150, message = "舒张压数值异常")
    private Integer diastolic;

    /** 血糖 */
    @DecimalMin(
            value = "0.0",
            inclusive = false,
            message = "血糖必须大于0"
    )
    private BigDecimal bloodSugar;

    /** 心率 */
    @Min(value = 30, message = "心率数值异常")
    @Max(value = 220, message = "心率数值异常")
    private Integer heartRate;

    /** 体重，单位kg*/
    @DecimalMin(
            value = "0.1",
            message = "体重必须大于0"
    )
    private BigDecimal weight;
    /** 备注 */
    private String memo;
    /** 记录时间，不传时由服务器端使用当前时间 */
    private LocalDateTime recordedTime;
}
