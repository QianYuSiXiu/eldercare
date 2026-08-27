package com.example.eldercare.core.vo;

import lombok.Data;

/**
 * 评测题目选项 VO
 */
@Data
public class AssessmentOptionVO {
    /** 选项文本 */
    private String text;
    /** 选项分值（计分题有效） */
    private Integer score;
    /** 选项含义说明 */
    private String meaning;
}
