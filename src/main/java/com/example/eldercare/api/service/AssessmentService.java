package com.example.eldercare.api.service;

import com.example.eldercare.core.dto.AssessmentSubmitDTO;
import com.example.eldercare.core.vo.AssessmentHistoryVO;
import com.example.eldercare.core.vo.AssessmentQuestionnaireVO;
import com.example.eldercare.core.vo.AssessmentSubmitVO;

import java.util.List;

/**
 * 会员端健康评测业务接口
 */
public interface AssessmentService {

    /** 已发布问卷列表 */
    List<AssessmentQuestionnaireVO> listPublished();

    /** 问卷详情（含题目） */
    AssessmentQuestionnaireVO detail(Long questionnaireId);

    /** 提交评测：计算规则分 + 落库 + 奖励积分，返回结果 ID 与规则分 */
    AssessmentSubmitVO submit(AssessmentSubmitDTO dto);

    /** 历史记录列表 */
    List<AssessmentHistoryVO> history();

    /** 历史记录详情（校验归属） */
    AssessmentHistoryVO historyDetail(Long id);
}
