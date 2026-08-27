package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 系统配置模块
 * */
@Data
public class UpdateConfigDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "配置值不能为空")
    private String configValue;
}