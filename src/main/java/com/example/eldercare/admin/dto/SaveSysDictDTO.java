package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
public class SaveSysDictDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "字典类型不能为空")
    private String dictType;

    @NotBlank(message = "字典编码不能为空")
    private String dictCode;

    @NotBlank(message = "字典名称不能为空")
    private String dictName;

    private String dictValue;

    private Integer status = 1;

    private Integer sortNo = 0;

    private String remark;
}
