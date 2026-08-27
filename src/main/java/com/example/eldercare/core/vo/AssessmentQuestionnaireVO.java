package com.example.eldercare.core.vo;

import lombok.Data;

import java.util.List;

/**
 * 评测问卷详情 VO（会员端，含题目列表）
 */
@Data
public class AssessmentQuestionnaireVO {
    private Long id;
    private String title;
    private String description;
    private Integer totalScore;
    private Integer passScore;
    private List<AssessmentQuestionVO> questions;
}
