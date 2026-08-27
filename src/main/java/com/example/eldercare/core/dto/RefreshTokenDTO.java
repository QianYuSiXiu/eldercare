package com.example.eldercare.core.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 刷新访问令牌请求参数
 * */
@Data
public class RefreshTokenDTO {
    private static final long serialVersionUID = 1L;
    @NotBlank(message = "Refresh Token 不能为空")
    private String refreshToken;
}
