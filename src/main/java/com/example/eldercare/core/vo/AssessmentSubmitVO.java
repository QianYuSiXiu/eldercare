package com.example.eldercare.core.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评测提交结果 VO
 * <p>返回 resultId 供前端触发 AI 评测分析，ruleScore 供即时展示。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentSubmitVO {
    /** 评测结果 ID */
    private Long id;
    /** 规则分（百分制） */
    private Integer ruleScore;
}
