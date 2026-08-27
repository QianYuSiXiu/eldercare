package com.example.eldercare.core.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 会员端健康评测提交 DTO
 */
@Data
public class AssessmentSubmitDTO {

    @NotNull(message = "问卷 ID 不能为空")
    private Long questionnaireId;

    @NotEmpty(message = "答案不能为空")
    @Valid
    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        @NotNull(message = "题目 ID 不能为空")
        private Long questionId;

        /** 答案：单选为选项文本，文本题为自由文本 */
        private String answer;
    }
}
