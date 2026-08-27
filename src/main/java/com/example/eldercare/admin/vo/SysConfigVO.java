package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 系统配置模块
 * */
@Data
public class SysConfigVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String configKey;

    private String configValue;

    private String description;
}
