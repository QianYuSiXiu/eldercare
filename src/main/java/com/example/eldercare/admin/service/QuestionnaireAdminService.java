package com.example.eldercare.admin.service;

import com.example.eldercare.admin.dto.QuestionnaireCreateDTO;
import com.example.eldercare.admin.dto.QuestionnaireUpdateDTO;
import com.example.eldercare.admin.vo.QuestionnaireVO;

import java.util.List;

/**
 * 测评模块
 * */
public interface QuestionnaireAdminService {

    List<QuestionnaireVO> list();

    QuestionnaireVO getById(Long id);

    void create(QuestionnaireCreateDTO dto);

    void update(Long id, QuestionnaireUpdateDTO dto);

    void delete(Long id);
}