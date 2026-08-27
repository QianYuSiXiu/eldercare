package com.example.eldercare.admin.controller;

import com.example.eldercare.admin.dto.ActivityCreateDTO;
import com.example.eldercare.admin.dto.ActivityUpdateDTO;
import com.example.eldercare.admin.service.ActivityAdminService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import com.example.eldercare.admin.vo.ActivityRegistrationVO;
import com.example.eldercare.entity.CommunityActivity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理活动
 * 标注 `@RequireRole(RoleEnum.ADMIN)`，锁定 6 个标准的管理端活动接口
 * */
@RestController
@RequestMapping("/api/admin/activity")
@RequiredArgsConstructor
@RequireRole(RoleEnum.ADMIN)
public class ActivityAdminController {
    private final ActivityAdminService activityService;

    @GetMapping
    public Result<List<CommunityActivity>> list(){
        return Result.success(activityService.list());
    }

    @GetMapping("/{id}")
    public Result<CommunityActivity> create(@PathVariable Long id){
        return Result.success(activityService.getById(id));
    }

    @PostMapping
    public Result<Void> create(
            @Valid @RequestBody ActivityCreateDTO dto){
        activityService.create(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(
            @PathVariable Long id,
            @Valid @RequestBody ActivityUpdateDTO dto){
        activityService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id){
        activityService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}/registrations")
    public Result<List<ActivityRegistrationVO>> registrations(
            @PathVariable Long id) {
        return Result.success(activityService.listRegistrations(id));
    }

}
