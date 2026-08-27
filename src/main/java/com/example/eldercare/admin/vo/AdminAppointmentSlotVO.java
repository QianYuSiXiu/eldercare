package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AdminAppointmentSlotVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long packageId;
    private LocalDate appointDate;
    private String timeRange;
    private Integer maxCount;
    private Integer currentCount;
    private Integer remainingCount; // 派生展示字段 (maxCount - currentCount)
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
