package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 测评模块
 * 管理端创建问卷请求
 */
@Data
public class QuestionnaireCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 问卷标题
     */
    @NotBlank(message = "问卷标题不能为空")
    private String title;

    /**
     * 问卷描述
     */
    private String description;

    /**
     * 问卷满分
     * 实际最终值由题目中的计分题 maxScore 汇总得到。
     */
    @NotNull(message = "问卷满分不能为空")
    @Min(value = 0, message = "问卷满分不能小于0")
    private Integer totalScore;

    /**
     * 百分制及格线
     */
    @NotNull(message = "及格分数线不能为空")
    @Min(value = 0, message = "及格分数线不能小于0")
    @Max(value = 100, message = "及格分数线不能超过100")
    private Integer passScore;

    /**
     * 等级规则 JSON
     */
    private String gradeRules;

    /**
     * 问卷状态
     * 默认由 Service 设置为“草稿”。
     */
    private String status;
}