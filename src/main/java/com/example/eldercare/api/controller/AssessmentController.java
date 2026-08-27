package com.example.eldercare.api.controller;

import com.example.eldercare.api.service.AssessmentService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.dto.AssessmentSubmitDTO;
import com.example.eldercare.core.enums.RoleEnum;
import com.example.eldercare.core.vo.AssessmentHistoryVO;
import com.example.eldercare.core.vo.AssessmentQuestionnaireVO;
import com.example.eldercare.core.vo.AssessmentSubmitVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会员端健康评测接口
 * <p>
 * 路径对齐前端 assessment.js 约定：/api/member/assessment/**
 * </p>
 */
@RestController
@RequestMapping("/api/member/assessment")
@RequiredArgsConstructor
@RequireRole({RoleEnum.MEMBER, RoleEnum.ADMIN})
public class AssessmentController {

    private final AssessmentService assessmentService;

    /** 已发布问卷列表 */
    @GetMapping("/questionnaires")
    public Result<List<AssessmentQuestionnaireVO>> listQuestionnaires() {
        return Result.success(assessmentService.listPublished());
    }

    /** 问卷详情（含题目） */
    @GetMapping("/questionnaires/{id}")
    public Result<AssessmentQuestionnaireVO> getQuestionnaire(@PathVariable Long id) {
        return Result.success(assessmentService.detail(id));
    }

    /** 提交评测 */
    @PostMapping("/submit")
    public Result<AssessmentSubmitVO> submit(@Valid @RequestBody AssessmentSubmitDTO dto) {
        return Result.success(assessmentService.submit(dto));
    }

    /** 评测历史列表 */
    @GetMapping("/history")
    public Result<List<AssessmentHistoryVO>> history() {
        return Result.success(assessmentService.history());
    }

    /** 评测历史详情（返回 AI 评分与建议，供历史页展示） */
    @GetMapping("/history/{id}")
    public Result<AssessmentHistoryVO> historyDetail(@PathVariable Long id) {
        return Result.success(assessmentService.historyDetail(id));
    }
}
