package com.example.eldercare.core.vo;

import lombok.Data;

import java.util.List;

/**
 * 评测题目 VO（会员端，含解析后的选项列表）
 */
@Data
public class AssessmentQuestionVO {
    private Long id;
    private String content;
    private String type;
    private String scoreMode;
    private Integer maxScore;
    private Integer sortOrder;
    private List<AssessmentOptionVO> options;
}
