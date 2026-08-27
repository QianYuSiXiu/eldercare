package com.example.eldercare.admin.controller;

import com.example.eldercare.admin.dto.SaveSysDictDTO;
import com.example.eldercare.admin.service.SysDictAdminService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import com.example.eldercare.entity.SysDict;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dict")
@RequiredArgsConstructor
@RequireRole({RoleEnum.ADMIN})
public class SysDictController {

    private final SysDictAdminService sysDictAdminService;

    @GetMapping
    public Result<List<SysDict>> list(@RequestParam(value = "dictType", required = false) String dictType) {
        return Result.success(sysDictAdminService.list(dictType));
    }

    @GetMapping("/{id}")
    public Result<SysDict> get(@PathVariable Long id) {
        return Result.success(sysDictAdminService.getById(id));
    }

    @PostMapping
    public Result<SysDict> create(@Valid @RequestBody SaveSysDictDTO dto) {
        return Result.success(sysDictAdminService.add(dto));
    }

    @PutMapping("/{id}")
    public Result<SysDict> update(@PathVariable Long id, @Valid @RequestBody SaveSysDictDTO dto) {
        return Result.success(sysDictAdminService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysDictAdminService.delete(id);
        return Result.success();
    }
}
