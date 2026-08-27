package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员基础信息
 * */
@Data
public class MemberVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String phone;
    private String realName;
    private String gender;
    private LocalDate birthDate;
    private BigDecimal height;
    private String avatar;
    private String emergencyContact;
    private String memberLevel;
    private Integer points;
    private String status;
    private String role;
    private LocalDateTime createTime;
}
