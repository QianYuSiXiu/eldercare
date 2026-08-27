package com.example.eldercare.core.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 健康记录展示VO
 * */
@Data
public class HealthRecordVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Integer systolic;
    private Integer diastolic;
    private BigDecimal bloodSugar;
    private Integer heartRate;
    private BigDecimal weight;
    private BigDecimal bmi;
    private String memo;
    private LocalDateTime recordedTime;
}

/*
* 这里故意没有
* UserId deleted createTime updateTime
* 这些属于内部数据，不给会员看
* */
