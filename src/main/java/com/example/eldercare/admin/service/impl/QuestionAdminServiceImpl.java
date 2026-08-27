package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.QuestionCreateDTO;
import com.example.eldercare.admin.dto.QuestionUpdateDTO;
import com.example.eldercare.admin.service.QuestionAdminService;
import com.example.eldercare.admin.vo.QuestionVO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.Question;
import com.example.eldercare.entity.Questionnaire;
import com.example.eldercare.mapper.AdminQuestionMapper;
import com.example.eldercare.mapper.AdminQuestionnaireMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionAdminServiceImpl
        implements QuestionAdminService {

    private final AdminQuestionMapper questionMapper;

    private final AdminQuestionnaireMapper questionnaireMapper;

    @Override
    public List<QuestionVO> listByQuestionnaireId(
            Long questionnaireId
    ) {

        checkQuestionnaire(questionnaireId);

        return questionMapper
                .selectByQuestionnaireId(questionnaireId)
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    @Transactional
    public void create(
            Long questionnaireId,
            QuestionCreateDTO dto
    ) {

        checkQuestionnaire(questionnaireId);

        validateQuestion(dto);

        Question question =
                new Question();

        BeanUtils.copyProperties(
                dto,
                question
        );

        question.setQuestionnaireId(
                questionnaireId
        );

        questionMapper.insert(question);

        refreshQuestionnaireTotalScore(
                questionnaireId
        );
    }

    @Override
    @Transactional
    public void update(
            Long questionId,
            QuestionUpdateDTO dto
    ) {

        Question question =
                questionMapper.selectById(questionId);

        if (question == null) {
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "题目不存在"
            );
        }

        validateQuestion(dto);

        question.setContent(dto.getContent());
        question.setType(dto.getType());
        question.setScoreMode(dto.getScoreMode());
        question.setOptions(dto.getOptions());
        question.setMaxScore(dto.getMaxScore());
        question.setSortOrder(dto.getSortOrder());

        questionMapper.update(question);

        refreshQuestionnaireTotalScore(
                question.getQuestionnaireId()
        );
    }

    @Override
    @Transactional
    public void delete(Long questionId) {

        Question question =
                questionMapper.selectById(questionId);

        if (question == null) {
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "题目不存在"
            );
        }

        Long questionnaireId =
                question.getQuestionnaireId();

        questionMapper.deleteById(questionId);

        refreshQuestionnaireTotalScore(
                questionnaireId
        );
    }

    private void checkQuestionnaire(
            Long questionnaireId
    ) {

        Questionnaire questionnaire =
                questionnaireMapper.selectById(
                        questionnaireId
                );

        if (questionnaire == null) {
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "所属问卷不存在"
            );
        }
    }

    private void validateQuestion(
            QuestionCreateDTO dto
    ) {

        validateType(
                dto.getType()
        );

        validateScoreMode(
                dto.getScoreMode()
        );

        validateScore(
                dto.getScoreMode(),
                dto.getMaxScore()
        );

        validateOptions(
                dto.getType(),
                dto.getScoreMode(),
                dto.getOptions()
        );
    }

    private void validateQuestion(
            QuestionUpdateDTO dto
    ) {

        validateType(
                dto.getType()
        );

        validateScoreMode(
                dto.getScoreMode()
        );

        validateScore(
                dto.getScoreMode(),
                dto.getMaxScore()
        );

        validateOptions(
                dto.getType(),
                dto.getScoreMode(),
                dto.getOptions()
        );
    }

    private void validateType(String type) {

        if (!"单选".equals(type)
                && !"多选".equals(type)
                && !"文本".equals(type)) {

            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "题目类型只能是单选、多选或文本"
            );
        }
    }

    private void validateScoreMode(
            String scoreMode
    ) {

        if (!"计分".equals(scoreMode)
                && !"非计分".equals(scoreMode)) {

            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "计分模式只能是计分或非计分"
            );
        }
    }

    private void validateScore(
            String scoreMode,
            Integer maxScore
    ) {

        if ("计分".equals(scoreMode)
                && (maxScore == null
                || maxScore <= 0)) {

            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "计分题的题目满分必须大于0"
            );
        }

        if ("非计分".equals(scoreMode)
                && maxScore != null
                && maxScore < 0) {

            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "题目满分不能小于0"
            );
        }
    }

    private void validateOptions(
            String type,
            String scoreMode,
            String options
    ) {

        /*
         * 文本题不需要 options。
         */
        if ("文本".equals(type)) {
            return;
        }

        if (options == null
                || options.isBlank()) {

            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "单选或多选题必须配置选项"
            );
        }

        /*
         * 这里只做第一层结构校验。
         *
         * 由于当前项目 options 在 Entity 中
         * 按 JSON 字符串保存，所以不在这里
         * 强行引入新的 JSON Entity。
         */
        String value = options.trim();

        if (!value.startsWith("[")
                || !value.endsWith("]")) {

            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "options 必须是 JSON 数组"
            );
        }

        /*
         * 计分题要求选项中存在 score。
         * 更严格的 JSON 字段校验可以在后续
         * 前端联调时继续增强。
         */
        if ("计分".equals(scoreMode)
                && !value.contains("\"score\"")) {

            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "计分题的 options 必须包含 score"
            );
        }
    }

    private void refreshQuestionnaireTotalScore(
            Long questionnaireId
    ) {

        Integer totalScore =
                questionnaireMapper.sumQuestionMaxScore(
                        questionnaireId
                );

        if (totalScore == null) {
            totalScore = 0;
        }

        questionnaireMapper.updateTotalScore(
                questionnaireId,
                totalScore
        );
    }

    private QuestionVO toVO(
            Question question
    ) {

        QuestionVO vo =
                new QuestionVO();

        BeanUtils.copyProperties(
                question,
                vo
        );

        return vo;
    }
}