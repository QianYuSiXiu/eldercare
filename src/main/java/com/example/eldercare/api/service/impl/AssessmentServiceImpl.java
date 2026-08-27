package com.example.eldercare.api.service.impl;

import com.example.eldercare.api.service.AssessmentService;
import com.example.eldercare.api.service.PointService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.dto.AssessmentSubmitDTO;
import com.example.eldercare.core.enums.PointTypeEnum;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.vo.AssessmentHistoryVO;
import com.example.eldercare.core.vo.AssessmentOptionVO;
import com.example.eldercare.core.vo.AssessmentQuestionVO;
import com.example.eldercare.core.vo.AssessmentQuestionnaireVO;
import com.example.eldercare.core.vo.AssessmentSubmitVO;
import com.example.eldercare.entity.AssessmentResult;
import com.example.eldercare.entity.Question;
import com.example.eldercare.entity.Questionnaire;
import com.example.eldercare.mapper.AssessmentResultMapper;
import com.example.eldercare.mapper.QuestionMapper;
import com.example.eldercare.mapper.QuestionnaireMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 会员端健康评测业务实现
 * <p>
 * 规则分：计分题获得的分数之和 / 问卷总分 × 100（百分制）。
 * 提交成功后奖励 20 积分（与既有 PointTypeEnum.ASSESSMENT_COMPLETE 对齐）。
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {

    private static final int ASSESSMENT_REWARD_POINTS = 20;

    private final QuestionnaireMapper questionnaireMapper;
    private final QuestionMapper questionMapper;
    private final AssessmentResultMapper assessmentResultMapper;
    private final PointService pointService;
    private final ObjectMapper objectMapper;

    @Override
    public List<AssessmentQuestionnaireVO> listPublished() {
        List<Questionnaire> list = questionnaireMapper.selectPublishedList();
        return list.stream().map(q -> {
            AssessmentQuestionnaireVO vo = new AssessmentQuestionnaireVO();
            BeanUtils.copyProperties(q, vo);
            return vo;
        }).toList();
    }

    @Override
    public AssessmentQuestionnaireVO detail(Long questionnaireId) {
        Questionnaire questionnaire = questionnaireMapper.selectById(questionnaireId);
        if (questionnaire == null || !"已发布".equals(questionnaire.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "问卷不存在或未发布");
        }

        AssessmentQuestionnaireVO vo = new AssessmentQuestionnaireVO();
        BeanUtils.copyProperties(questionnaire, vo);

        List<Question> questions = questionMapper.selectByQuestionnaireId(questionnaireId);
        vo.setQuestions(questions.stream().map(this::toQuestionVO).toList());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssessmentSubmitVO submit(AssessmentSubmitDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        Questionnaire questionnaire = questionnaireMapper.selectById(dto.getQuestionnaireId());
        if (questionnaire == null || !"已发布".equals(questionnaire.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "问卷不存在或未发布");
        }

        List<Question> questions = questionMapper.selectByQuestionnaireId(dto.getQuestionnaireId());
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, Function.identity()));

        // 计算规则分（计分题得分之和）
        int obtainedScore = 0;
        for (AssessmentSubmitDTO.AnswerItem item : dto.getAnswers()) {
            Question question = questionMap.get(item.getQuestionId());
            if (question == null) {
                continue;
            }
            if ("计分".equals(question.getScoreMode())) {
                obtainedScore += scoreOf(question, item.getAnswer());
            }
        }

        int totalScore = questionnaire.getTotalScore() == null ? 0 : questionnaire.getTotalScore();
        int ruleScore = totalScore > 0
                ? new BigDecimal(obtainedScore)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalScore), 0, RoundingMode.HALF_UP)
                    .intValue()
                : 0;

        // 答案快照落库
        String answersJson = toJson(dto.getAnswers());
        AssessmentResult result = new AssessmentResult();
        result.setUserId(userId);
        result.setQuestionnaireId(dto.getQuestionnaireId());
        result.setAnswers(answersJson);
        result.setRuleScore(ruleScore);
        int rows = assessmentResultMapper.insert(result);
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "评测结果保存失败");
        }

        // 奖励积分
        pointService.addPoints(
                userId,
                ASSESSMENT_REWARD_POINTS,
                PointTypeEnum.ASSESSMENT_COMPLETE,
                "完成健康评测赠送积分",
                result.getId()
        );

        return new AssessmentSubmitVO(result.getId(), ruleScore);
    }

    @Override
    public List<AssessmentHistoryVO> history() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        List<AssessmentResult> list = assessmentResultMapper.selectByUserId(userId);
        return list.stream().map(this::toHistoryVO).toList();
    }

    @Override
    public AssessmentHistoryVO historyDetail(Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        AssessmentResult result = assessmentResultMapper.selectById(id);
        if (result == null || !userId.equals(result.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评测记录不存在");
        }
        return toHistoryVO(result);
    }

    private AssessmentHistoryVO toHistoryVO(AssessmentResult r) {
        AssessmentHistoryVO vo = new AssessmentHistoryVO();
        BeanUtils.copyProperties(r, vo);
        return vo;
    }

    // ==================== 私有辅助 ====================

    private AssessmentQuestionVO toQuestionVO(Question q) {
        AssessmentQuestionVO vo = new AssessmentQuestionVO();
        BeanUtils.copyProperties(q, vo);
        vo.setOptions(parseOptions(q.getOptions()));
        return vo;
    }

    /** 解析题目选项 JSON 数组，兼容缺字段/解析失败 */
    private List<AssessmentOptionVO> parseOptions(String optionsJson) {
        List<AssessmentOptionVO> result = new ArrayList<>();
        if (optionsJson == null || optionsJson.isBlank()) {
            return result;
        }
        try {
            AssessmentOptionVO[] arr = objectMapper.readValue(optionsJson, AssessmentOptionVO[].class);
            if (arr != null) {
                return new ArrayList<>(List.of(arr));
            }
        } catch (Exception e) {
            log.warn("题目选项 JSON 解析失败: {}", e.getMessage());
        }
        return result;
    }

    /** 根据答案文本匹配选项分值 */
    private int scoreOf(Question question, String answerText) {
        if (answerText == null) {
            return 0;
        }
        List<AssessmentOptionVO> options = parseOptions(question.getOptions());
        for (AssessmentOptionVO option : options) {
            if (answerText.equals(option.getText())) {
                return option.getScore() == null ? 0 : option.getScore();
            }
        }
        return 0;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("答案快照序列化失败: {}", e.getMessage());
            return "[]";
        }
    }
}
