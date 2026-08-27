package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理员查看报名人员名单
 * */
@Data
public class ActivityRegistrationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private String phone;

    private String realName;

    private String status;

    private LocalDateTime registrationTime;

    private LocalDateTime checkInTime;
}