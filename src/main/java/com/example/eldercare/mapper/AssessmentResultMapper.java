package com.example.eldercare.mapper;

import com.example.eldercare.entity.AssessmentResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AssessmentResultMapper {

    /** 根据主键查询评测结果 */
    AssessmentResult selectById(@Param("id") Long id);

    /** 查询当前用户的评测结果列表（按时间倒序） */
    List<AssessmentResult> selectByUserId(@Param("userId") Long userId);

    /** 新增评测结果（返回自增主键） */
    int insert(AssessmentResult result);

    /** 回写 AI 评分与建议 */
    int updateAiResult(
            @Param("id") Long id,
            @Param("aiScore") Integer aiScore,
            @Param("aiSuggestion") String aiSuggestion
    );
}
