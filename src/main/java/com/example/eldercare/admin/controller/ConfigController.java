package com.example.eldercare.admin.controller;

import com.example.eldercare.admin.dto.UpdateConfigDTO;
import com.example.eldercare.admin.service.ConfigAdminService;
import com.example.eldercare.admin.vo.SysConfigVO;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 配置项模块控制器
 * */
@RestController
@RequestMapping("/api/admin/config")
@RequiredArgsConstructor
@RequireRole({RoleEnum.ADMIN})
public class ConfigController {
    private final ConfigAdminService configService;
    @GetMapping
    public Result<List<SysConfigVO>> list() {
        return Result.success(configService.list());
    }

    @GetMapping("/{key}")
    public Result<SysConfigVO> get(@PathVariable String key) {
        return Result.success(configService.getByKey(key));
    }

    @PutMapping("/{key}")
    public Result<Void> update(
            @PathVariable String key,
            @Valid @RequestBody UpdateConfigDTO dto) {
        configService.update(key, dto);
        return Result.success();
    }

}
