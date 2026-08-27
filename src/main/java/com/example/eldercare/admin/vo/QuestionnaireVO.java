package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 测评模块
 * 管理端问卷展示 VO
 */
@Data
public class QuestionnaireVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String title;

    private String description;

    private String status;

    private Integer totalScore;

    private Integer passScore;

    private String gradeRules;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}