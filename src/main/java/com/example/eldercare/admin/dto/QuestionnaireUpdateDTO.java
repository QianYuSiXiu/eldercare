package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 测评模块
 * 管理端修改问卷请求
 */
@Data
public class QuestionnaireUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "问卷标题不能为空")
    private String title;

    private String description;

    @NotNull(message = "问卷满分不能为空")
    @Min(value = 0, message = "问卷满分不能小于0")
    private Integer totalScore;

    @NotNull(message = "及格分数线不能为空")
    @Min(value = 0, message = "及格分数线不能小于0")
    @Max(value = 100, message = "及格分数线不能超过100")
    private Integer passScore;

    private String gradeRules;

    /**
     * 草稿 / 已发布
     */
    private String status;
}