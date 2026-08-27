package com.example.eldercare.admin.controller;

import com.example.eldercare.admin.dto.QuestionCreateDTO;
import com.example.eldercare.admin.dto.QuestionUpdateDTO;
import com.example.eldercare.admin.dto.QuestionnaireCreateDTO;
import com.example.eldercare.admin.dto.QuestionnaireUpdateDTO;
import com.example.eldercare.admin.service.QuestionAdminService;
import com.example.eldercare.admin.service.QuestionnaireAdminService;
import com.example.eldercare.admin.vo.QuestionVO;
import com.example.eldercare.admin.vo.QuestionnaireVO;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 测评模块管理端控制器
 * */
@RestController
@RequestMapping("/api/admin/assessment")
@RequiredArgsConstructor
@RequireRole(RoleEnum.ADMIN)
public class AssessmentAdminController {

    private final QuestionnaireAdminService questionnaireService;
    private final QuestionAdminService questionService;

    /**
     * 问卷列表
     */
    @GetMapping("/questionnaires")
    public Result<List<QuestionnaireVO>> listQuestionnaires() {

        return Result.success(
                questionnaireService.list()
        );
    }

    /**
     * 创建问卷
     */
    @PostMapping("/questionnaires")
    public Result<Void> createQuestionnaire(
            @Valid
            @RequestBody
            QuestionnaireCreateDTO dto
    ) {

        questionnaireService.create(dto);

        return Result.success();
    }

    /**
     * 查询问卷详情
     */
    @GetMapping("/questionnaires/{id}")
    public Result<QuestionnaireVO> getQuestionnaire(
            @PathVariable Long id
    ) {

        return Result.success(
                questionnaireService.getById(id)
        );
    }

    /**
     * 修改问卷
     *
     * status 可以在这里实现：
     * 草稿 -> 已发布
     * 已发布 -> 草稿
     */
    @PutMapping("/questionnaires/{id}")
    public Result<Void> updateQuestionnaire(
            @PathVariable Long id,
            @Valid
            @RequestBody
            QuestionnaireUpdateDTO dto
    ) {

        questionnaireService.update(id, dto);

        return Result.success();
    }

    /**
     * 删除问卷
     */
    @DeleteMapping("/questionnaires/{id}")
    public Result<Void> deleteQuestionnaire(
            @PathVariable Long id
    ) {

        questionnaireService.delete(id);

        return Result.success();
    }

    /**
     * 查询问卷题目
     */
    @GetMapping("/questionnaires/{id}/questions")
    public Result<List<QuestionVO>> listQuestions(
            @PathVariable Long id
    ) {

        return Result.success(
                questionService.listByQuestionnaireId(id)
        );
    }

    /**
     * 新增题目
     */
    @PostMapping("/questionnaires/{id}/questions")
    public Result<Void> createQuestion(
            @PathVariable Long id,
            @Valid
            @RequestBody
            QuestionCreateDTO dto
    ) {

        questionService.create(id, dto);

        return Result.success();
    }

    /**
     * 修改题目
     */
    @PutMapping("/questions/{questionId}")
    public Result<Void> updateQuestion(
            @PathVariable Long questionId,
            @Valid
            @RequestBody
            QuestionUpdateDTO dto
    ) {

        questionService.update(
                questionId,
                dto
        );

        return Result.success();
    }

    /**
     * 删除题目
     */
    @DeleteMapping("/questions/{questionId}")
    public Result<Void> deleteQuestion(
            @PathVariable Long questionId
    ) {

        questionService.delete(
                questionId
        );

        return Result.success();
    }
}