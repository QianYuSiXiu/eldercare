package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 测评模块
 * 管理端题目展示 VO
 */
@Data
public class QuestionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long questionnaireId;

    private String content;

    private String type;

    private String scoreMode;

    private String options;

    private Integer maxScore;

    private Integer sortOrder;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}