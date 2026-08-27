package com.example.eldercare.mapper;


import com.example.eldercare.entity.Questionnaire;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 测评模块管理端
 * */
@Mapper
public interface AdminQuestionnaireMapper {

    /**
     * 查询全部未删除问卷
     */
    List<Questionnaire> selectList();

    /**
     * 根据 ID 查询问卷
     */
    Questionnaire selectById(@Param("id") Long id);

    /**
     * 新增问卷
     */
    int insert(Questionnaire questionnaire);

    /**
     * 修改问卷
     */
    int update(Questionnaire questionnaire);

    /**
     * 逻辑删除问卷
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据问卷 ID 重新统计计分题总分
     */
    Integer sumQuestionMaxScore(
            @Param("questionnaireId") Long questionnaireId
    );

    /**
     * 更新问卷总分
     */
    int updateTotalScore(
            @Param("id") Long id,
            @Param("totalScore") Integer totalScore
    );
}