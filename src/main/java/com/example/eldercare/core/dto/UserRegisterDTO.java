package com.example.eldercare.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求DTO（入参）
 * */
@Data
public class UserRegisterDTO {
    private static final long serialVersionUID = 1L; // 序列化版本号

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "密码不能为空")
    @Size(min = 8,max= 20,message = "密码长度在8到20个字符之间")
    private String password;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "短信验证码不能为空")
    @Size(min = 4,max = 6,message = "短信验证码长度为4到6个字符")
    private String smsCode;
}
