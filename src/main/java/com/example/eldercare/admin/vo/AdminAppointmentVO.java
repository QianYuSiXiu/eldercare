package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 管理端全量预约展示对象 (4 表联查)
 */
@Data
public class AdminAppointmentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String phone;
    private String realName;

    private Long packageId;
    private String packageName;

    private Long slotId;
    private LocalDate appointDate;
    private String timeRange;

    private String status;

    private String reportUrl;
    private String originalFilename;
    private LocalDateTime reportUploadTime;
    private Long uploadAdminId;
    private LocalDateTime createTime;
}