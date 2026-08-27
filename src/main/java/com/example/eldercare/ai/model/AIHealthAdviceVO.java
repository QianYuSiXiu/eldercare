package com.example.eldercare.ai.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 健康建议返回对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIHealthAdviceVO {
    /** AI 生成的健康建议文本（Markdown） */
    private String content;
}
