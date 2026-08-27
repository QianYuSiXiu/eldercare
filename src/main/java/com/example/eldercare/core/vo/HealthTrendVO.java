package com.example.eldercare.core.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 健康趋势统计VO
 * */
@Data
public class HealthTrendVO {
    private static final long serialVersionUID = 1L;

    /** 指标名称 */
    private String indicator;

    /** 平均值 */
    private BigDecimal average;

    /** 最大值 */
    private BigDecimal max;

    /** 最小值 */
    private BigDecimal min;
}
