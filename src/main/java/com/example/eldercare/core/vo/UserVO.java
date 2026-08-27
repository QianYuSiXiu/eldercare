package com.example.eldercare.core.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户展示信息VO（脱敏安全出参）
 * 专门展示给前端的用户数据，
 * 彻底剔除 `password`、`deleted` 等敏感或内部字段
 * */
@Data
public class UserVO implements Serializable {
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
