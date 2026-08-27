package com.example.eldercare.mapper;

import com.example.eldercare.entity.Questionnaire;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionnaireMapper {
    Questionnaire selectById(@Param("id") Long id);

    /** 查询已发布问卷列表（会员端） */
    List<Questionnaire> selectPublishedList();
}
