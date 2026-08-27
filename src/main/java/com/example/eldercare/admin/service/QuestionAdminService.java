package com.example.eldercare.admin.service;

import com.example.eldercare.admin.dto.QuestionCreateDTO;
import com.example.eldercare.admin.dto.QuestionUpdateDTO;
import com.example.eldercare.admin.vo.QuestionVO;

import java.util.List;

/**
 * 测评模块
 * */
public interface QuestionAdminService {

    List<QuestionVO> listByQuestionnaireId(Long questionnaireId);

    void create(
            Long questionnaireId,
            QuestionCreateDTO dto
    );

    void update(
            Long questionId,
            QuestionUpdateDTO dto
    );

    void delete(Long questionId);
}