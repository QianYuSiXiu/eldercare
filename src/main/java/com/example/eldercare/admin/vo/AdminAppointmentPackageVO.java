package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端体检套餐展示 VO
 */
@Data
public class AdminAppointmentPackageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String coverUrl;

    private String description;

    private BigDecimal price;

    private String suitablePeople;

    private String items;

    private String status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}