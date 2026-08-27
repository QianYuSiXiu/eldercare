package com.example.eldercare.admin.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class AppointmentQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String phone;
    private String realName;
    private Long packageId;
    private LocalDate appointDate;
    private String status;

    private Integer pageNum = 1;
    private Integer pageSize = 10;
}