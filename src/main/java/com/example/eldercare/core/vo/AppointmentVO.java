package com.example.eldercare.core.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * “我的预约”展示对象
 * */
@Data
public class AppointmentVO {
    private static final long serialVersionUID = 1L;
    /** 预约 ID */
    private Long id;
    /** 套餐 ID */
    private Long packageId;
    /** 套餐名称 */
    private String packageName;
    /** 时段 ID */
    private Long slotId;
    /** 预约日期 */
    private LocalDate appointDate;
    /** 时间段 */
    private String timeRange;
    /** 预约状态 */
    private String status;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
