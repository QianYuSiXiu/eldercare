package com.example.eldercare.mapper;

import com.example.eldercare.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionMapper {
    Question selectById(@Param("id") Long id);

    /** 查询某问卷下的全部题目（按排序号正序） */
    List<Question> selectByQuestionnaireId(@Param("questionnaireId") Long questionnaireId);
}
