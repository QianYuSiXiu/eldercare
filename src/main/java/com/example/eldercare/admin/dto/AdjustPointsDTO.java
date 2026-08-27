package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 会员积分手动调账
 * */
@Data
public class AdjustPointsDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /** 调整额度 （正数增加吗，负数减少）*/
    @NotNull(message = "调整额度不能为空")
    private Integer amount;

    /** 调整原因/业务说明（必填，用于审计溯源） */
    @NotBlank(message = "调整原因/业务说明不能为空")
    private String description;

}
