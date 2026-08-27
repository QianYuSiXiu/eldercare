package com.example.eldercare.api.controller;

import com.example.eldercare.api.service.AppointmentService;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.dto.AppointmentCreateDTO;
import com.example.eldercare.core.vo.AppointmentPackageVO;
import com.example.eldercare.core.vo.AppointmentSlotVO;
import com.example.eldercare.core.vo.AppointmentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/member/appointment")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService appointmentService;

    /**
     * 查询指定套餐指定日期可以预约的时间段
     * GET
     * /api/member/appointment/slots
     * */
    @GetMapping("/slots")
    public Result<List<AppointmentSlotVO>> listAvailableSlots(
            @RequestParam Long packageId,
            @RequestParam LocalDate appointDate
    ) {
        List<AppointmentSlotVO> slots = appointmentService.
                listAvailableSlots(packageId,appointDate);
        return Result.success(slots);
    }

    /** 查询可预约套餐列表 */
    @GetMapping("/packages")
    public Result<List<AppointmentPackageVO>> listPackages() {
        return Result.success(appointmentService.listPackages());
    }

    /** 创建预约 */
    @PostMapping
    public Result<Void> create(
            @Valid @RequestBody AppointmentCreateDTO dto){
        appointmentService.createAppointment(dto);
        return Result.success();
    }

    /** 查询当前用户预约 */
    @GetMapping
    public Result<List<AppointmentVO>> listMyAppointments(){
        List<AppointmentVO> appointments = appointmentService.listMyAppointments();
        return Result.success(appointments);
    }

    /** 取消预约 */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id){
        appointmentService.cancelAppointment(id);
        return Result.success();
    }


}
