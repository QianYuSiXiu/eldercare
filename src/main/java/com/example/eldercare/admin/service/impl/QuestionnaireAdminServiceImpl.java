package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.QuestionnaireCreateDTO;
import com.example.eldercare.admin.dto.QuestionnaireUpdateDTO;
import com.example.eldercare.admin.service.QuestionnaireAdminService;
import com.example.eldercare.admin.vo.QuestionnaireVO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.Questionnaire;
import com.example.eldercare.mapper.AdminQuestionnaireMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionnaireAdminServiceImpl
        implements QuestionnaireAdminService {

    private final AdminQuestionnaireMapper questionnaireMapper;

    @Override
    public List<QuestionnaireVO> list() {

        return questionnaireMapper.selectList()
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public QuestionnaireVO getById(Long id) {

        Questionnaire questionnaire =
                questionnaireMapper.selectById(id);

        if (questionnaire == null) {
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "问卷不存在"
            );
        }

        return toVO(questionnaire);
    }

    @Override
    public void create(QuestionnaireCreateDTO dto) {

        validateStatus(dto.getStatus());

        Questionnaire questionnaire =
                new Questionnaire();

        BeanUtils.copyProperties(
                dto,
                questionnaire
        );

        if (questionnaire.getStatus() == null
                || questionnaire.getStatus().isBlank()) {

            questionnaire.setStatus("草稿");
        }

        questionnaireMapper.insert(questionnaire);
    }

    @Override
    public void update(
            Long id,
            QuestionnaireUpdateDTO dto
    ) {

        Questionnaire questionnaire =
                questionnaireMapper.selectById(id);

        if (questionnaire == null) {
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "问卷不存在"
            );
        }

        validateStatus(dto.getStatus());

        questionnaire.setTitle(dto.getTitle());
        questionnaire.setDescription(dto.getDescription());
        questionnaire.setTotalScore(dto.getTotalScore());
        questionnaire.setPassScore(dto.getPassScore());
        questionnaire.setGradeRules(dto.getGradeRules());

        if (dto.getStatus() != null
                && !dto.getStatus().isBlank()) {

            questionnaire.setStatus(dto.getStatus());
        }

        questionnaireMapper.update(questionnaire);
    }

    @Override
    public void delete(Long id) {

        Questionnaire questionnaire =
                questionnaireMapper.selectById(id);

        if (questionnaire == null) {
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "问卷不存在"
            );
        }

        questionnaireMapper.deleteById(id);
    }

    private void validateStatus(String status) {

        if (status == null || status.isBlank()) {
            return;
        }

        if (!"草稿".equals(status)
                && !"已发布".equals(status)) {

            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "问卷状态只能是草稿或已发布"
            );
        }
    }

    private QuestionnaireVO toVO(
            Questionnaire questionnaire
    ) {

        QuestionnaireVO vo =
                new QuestionnaireVO();

        BeanUtils.copyProperties(
                questionnaire,
                vo
        );

        return vo;
    }
}