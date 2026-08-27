package com.example.eldercare.core.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 预约时段展示对象
 *
 * 这里增加remainingCount
 * 是因为前端真正需要类似“剩余四个名额”
 * 而不是前端自己算 总数-约的
 * 所以在Service中转换再传
 * */
@Data
public class AppointmentSlotVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 时段ID */
    private Long id;

    /** 套餐ID */
    private Long packageId;

    /** 预约日期 */
    private LocalDate appointDate;

    /** 时间段 */
    private String timeRange;

    /** 最大预约人数 */
    private Integer maxCount;

    /** 当前预约人数 */
    private Integer currentCount;

    /** 剩余名额 */
    private Integer remainingCount;

    /** 状态 */
    private String status;

}
