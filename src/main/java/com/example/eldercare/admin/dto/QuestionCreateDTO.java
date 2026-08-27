package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 测评模块
 * 管理端创建问卷题目
 */
@Data
public class QuestionCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "题目内容不能为空")
    private String content;

    /**
     * 单选 / 多选 / 文本
     */
    @NotBlank(message = "题目类型不能为空")
    private String type;

    /**
     * 计分 / 非计分
     */
    @NotBlank(message = "计分模式不能为空")
    private String scoreMode;

    /**
     * JSON 选项
     */
    private String options;

    /**
     * 当前题目最大分值
     */
    @NotNull(message = "题目满分不能为空")
    @Min(value = 0, message = "题目满分不能小于0")
    private Integer maxScore;

    /**
     * 排序
     */
    @NotNull(message = "题目排序不能为空")
    @Min(value = 1, message = "题目排序必须大于0")
    private Integer sortOrder;
}