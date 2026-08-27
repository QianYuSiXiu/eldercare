package com.example.eldercare.ai.service.impl;

import com.example.eldercare.ai.exception.AiServiceException;
import com.example.eldercare.ai.model.AIAssessmentResultDTO;
import com.example.eldercare.ai.prompt.AnalysisPrompt;
import com.example.eldercare.ai.service.AIAssessmentService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.entity.AssessmentResult;
import com.example.eldercare.mapper.AssessmentResultMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/**
 * AI 评测分析实现
 * <p>
 * 读取评测结果（answers + rule_score），调用模型生成 AI 评分与建议，
 * 并把结果回写到 assessment_result 表。
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIAssessmentServiceImpl implements AIAssessmentService {

    private final ChatClient chatClient;
    private final AssessmentResultMapper assessmentResultMapper;
    private final ObjectMapper objectMapper;

    @Override
    public AIAssessmentResultDTO analyze(Long assessmentId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new AiServiceException(ResultCode.UNAUTHORIZED, "未登录或登录已过期");
        }
        if (assessmentId == null) {
            throw new AiServiceException(ResultCode.BAD_REQUEST, "评测结果 ID 不能为空");
        }

        AssessmentResult result = assessmentResultMapper.selectById(assessmentId);
        if (result == null || !userId.equals(result.getUserId())) {
            throw new AiServiceException(ResultCode.NOT_FOUND, "评测结果不存在或无权访问");
        }

        String prompt = AnalysisPrompt.buildAssessmentPrompt(result.getAnswers(), result.getRuleScore());
        String raw;
        try {
            raw = chatClient.prompt()
                    .system(AnalysisPrompt.ASSESSMENT_ROLE)
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("AI 评测分析调用失败: {}", e.getMessage(), e);
            throw new AiServiceException(ResultCode.INTERNAL_SERVER_ERROR, "AI 评测分析失败，请稍后再试");
        }

        AIAssessmentResultDTO dto = parseResult(raw);
        assessmentResultMapper.updateAiResult(assessmentId, dto.getAiScore(), dto.getAiSuggestion());
        return dto;
    }

    /** 解析模型返回的 JSON，失败时给出兜底，保证接口不中断 */
    private AIAssessmentResultDTO parseResult(String raw) {
        AIAssessmentResultDTO dto = new AIAssessmentResultDTO();
        try {
            // 去掉可能包裹的 ```json ... ``` 代码块标记
            String json = raw;
            if (raw != null) {
                String trimmed = raw.trim();
                int start = trimmed.indexOf('{');
                int end = trimmed.lastIndexOf('}');
                if (start >= 0 && end > start) {
                    json = trimmed.substring(start, end + 1);
                }
            }
            dto = objectMapper.readValue(json, AIAssessmentResultDTO.class);
        } catch (Exception e) {
            log.warn("AI 评测结果 JSON 解析失败，使用兜底: {}", e.getMessage());
        }
        if (dto.getAiScore() == null) {
            dto.setAiScore(0);
        }
        if (dto.getAiSuggestion() == null || dto.getAiSuggestion().isBlank()) {
            dto.setAiSuggestion("请结合个人情况，保持规律作息与均衡饮食，如有不适及时就医。");
        }
        return dto;
    }
}
