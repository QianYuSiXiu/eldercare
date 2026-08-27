package com.example.eldercare.ai.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户健康画像 DTO
 * <p>
 * AI 读取用户基础信息 + 最近健康指标后组装出的快照对象，
 * 作为 AI 健康分析的输入，避免把 entity 直接暴露给模型。
 * </p>
 */
@Data
@Builder
public class HealthProfileDTO {
    /** 姓名 */
    private String name;
    /** 年龄 */
    private Integer age;
    /** 性别 */
    private String gender;
    /** 身高 cm */
    private BigDecimal height;
    /** 体重 kg */
    private BigDecimal weight;
    /** BMI */
    private BigDecimal bmi;
    /** 最近收缩压 mmHg */
    private Integer systolic;
    /** 最近舒张压 mmHg */
    private Integer diastolic;
    /** 最近血糖 mmol/L */
    private BigDecimal bloodSugar;
    /** 最近心率 次/分 */
    private Integer heartRate;
    /** 备注 */
    private String memo;
}
