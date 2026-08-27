package com.example.eldercare.admin.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
public class UpdateMemberLevelDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    @NotBlank(message = "会员等级不能为空")
    private String memberLevel;
}
