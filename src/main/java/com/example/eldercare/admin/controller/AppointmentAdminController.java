package com.example.eldercare.admin.controller;

import com.example.eldercare.admin.dto.AppointmentPackageCreateDTO;
import com.example.eldercare.admin.dto.AppointmentPackageUpdateDTO;
import com.example.eldercare.admin.dto.AppointmentQueryDTO;
import com.example.eldercare.admin.dto.BatchCreateSlotsDTO;
import com.example.eldercare.admin.service.AppointmentAdminService;
import com.example.eldercare.admin.service.AppointmentPackageAdminService;
import com.example.eldercare.admin.service.AppointmentSlotAdminService;
import com.example.eldercare.admin.vo.AdminAppointmentPackageVO;
import com.example.eldercare.admin.vo.AdminAppointmentSlotVO;
import com.example.eldercare.admin.vo.AdminAppointmentVO;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.PageResult;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 * 统一管理端控制器
 * 管理端体检与预约管控控制器
 * 将套餐 CRUD、时段批量管理、
 * 预约多条件查询、确认、取消、报告上传整合为一个标准 RESTful 管理入口。
 * */
@RestController
@RequestMapping("/api/admin/appointment")
@RequiredArgsConstructor
@RequireRole(RoleEnum.ADMIN) // 🌟 仅限 ADMIN 权限
public class AppointmentAdminController {

    private final AppointmentPackageAdminService packageAdminService;
    private final AppointmentSlotAdminService slotAdminService;
    private final AppointmentAdminService appointmentAdminService;

    /* ================= 1. 体检套餐管理 ================= */

    @GetMapping("/packages")
    public Result<List<AdminAppointmentPackageVO>> listPackages() {
        return Result.success(packageAdminService.list());
    }

    @GetMapping("/packages/{id}")
    public Result<AdminAppointmentPackageVO> getPackage(@PathVariable("id") Long id) {
        return Result.success(packageAdminService.getById(id));
    }

    @PostMapping("/packages")
    public Result<Void> createPackage(@Valid @RequestBody AppointmentPackageCreateDTO dto) {
        packageAdminService.create(dto);
        return Result.success("体检套餐创建成功", null);
    }

    @PutMapping("/packages/{id}")
    public Result<Void> updatePackage(
            @PathVariable("id") Long id,
            @Valid @RequestBody AppointmentPackageUpdateDTO dto) {
        packageAdminService.update(id, dto);
        return Result.success("体检套餐修改成功", null);
    }

    @DeleteMapping("/packages/{id}")
    public Result<Void> deletePackage(@PathVariable("id") Long id) {
        packageAdminService.delete(id);
        return Result.success("体检套餐已删除", null);
    }

    /* ================= 2. 预约时段管理 ================= */

    @GetMapping("/slots")
    public Result<List<AdminAppointmentSlotVO>> listSlots(
            @RequestParam("packageId") Long packageId,
            @RequestParam("appointDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointDate) {
        return Result.success(slotAdminService.list(packageId, appointDate));
    }

    @PostMapping("/slots/batch")
    public Result<Void> batchCreateSlots(@Valid @RequestBody BatchCreateSlotsDTO dto) {
        slotAdminService.batchCreate(dto);
        return Result.success("预约时段批量生成成功", null);
    }

    @DeleteMapping("/slots/{id}")
    public Result<Void> deleteSlot(@PathVariable("id") Long id) {
        slotAdminService.delete(id);
        return Result.success("预约时段已删除", null);
    }

    /* ================= 3. 预约业务与报告上传 ================= */

    @GetMapping
    public Result<PageResult<AdminAppointmentVO>> listAppointments(AppointmentQueryDTO queryDTO) {
        return Result.success(appointmentAdminService.list(queryDTO));
    }

    @PutMapping("/{id}/confirm")
    public Result<Void> confirmAppointment(@PathVariable("id") Long id) {
        appointmentAdminService.confirm(id);
        return Result.success("预约已确认为生效状态", null);
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelAppointment(@PathVariable("id") Long id) {
        appointmentAdminService.cancel(id);
        return Result.success("预约已取消并已退还会员积分", null);
    }

    @PostMapping(value = "/{id}/report", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Void> uploadReport(
            @PathVariable("id") Long id,
            @RequestPart("file") MultipartFile file) {
        appointmentAdminService.uploadReport(id, file);
        return Result.success("体检报告上传成功，预约自动置为已完成", null);
    }
}