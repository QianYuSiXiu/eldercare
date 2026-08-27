package com.example.eldercare.core.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分流水展示 VO
 */
@Data
public class PointTransactionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String type;
    private Integer changeAmount;
    private Integer balanceAfter;
    private String description;
    private LocalDateTime createTime;
}