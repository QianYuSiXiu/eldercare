package com.example.eldercare.mapper;

import com.example.eldercare.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 测评模块
 * */
@Mapper
public interface AdminQuestionMapper {

    /**
     * 查询问卷下所有题目
     */
    List<Question> selectByQuestionnaireId(
            @Param("questionnaireId") Long questionnaireId
    );

    /**
     * 根据题目 ID 查询
     */
    Question selectById(@Param("id") Long id);

    /**
     * 新增题目
     */
    int insert(Question question);

    /**
     * 修改题目
     */
    int update(Question question);

    /**
     * 逻辑删除题目
     */
    int deleteById(@Param("id") Long id);
}
