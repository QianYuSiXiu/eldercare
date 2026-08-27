package com.example.eldercare.core.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评测历史记录 VO
 */
@Data
public class AssessmentHistoryVO {
    private Long id;
    private Long questionnaireId;
    private Integer ruleScore;
    private Integer aiScore;
    private String aiSuggestion;
    private LocalDateTime createTime;
}
