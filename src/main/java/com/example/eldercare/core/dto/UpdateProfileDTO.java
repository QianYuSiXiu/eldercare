package com.example.eldercare.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 会员修改个人资料请求参数
 */
@Data
public class UpdateProfileDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 真实姓名 */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    /** 性别 */
    private String gender;

    /**
     * 出生日期必须与 User.birthDate 保持 LocalDate 类型
     */
    private LocalDate birthDate;

    /**
     * 身高，单位：cm,必须与 User.height 保持 BigDecimal 类型
     */
    private BigDecimal height;

    /** 头像 URL */
    private String avatar;

    /** 紧急联系人电话 */
    @Pattern(
            regexp = "^1[3-9]\\d{9}$",
            message = "紧急联系人电话格式不正确"
    )
    private String emergencyContact;
}