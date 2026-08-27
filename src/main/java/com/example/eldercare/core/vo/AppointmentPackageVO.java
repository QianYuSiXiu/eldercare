package com.example.eldercare.core.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class AppointmentPackageVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String coverUrl;
    private String description;
    private Integer price;
    private String suitablePeople;
    private String items;
    private String status;
}
