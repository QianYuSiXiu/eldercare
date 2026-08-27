package com.example.eldercare.api.service;

import com.example.eldercare.core.dto.AppointmentCreateDTO;
import com.example.eldercare.core.vo.AppointmentPackageVO;
import com.example.eldercare.core.vo.AppointmentSlotVO;
import com.example.eldercare.core.vo.AppointmentVO;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {
    /** 查询所有可用体检套餐 */
    List<AppointmentPackageVO> listPackages();

    /** 查询指定套餐 指定日期的可预约时间段*/
    List<AppointmentSlotVO> listAvailableSlots(Long packageId, LocalDate appointDate);
    /** 创建体检预约 */
    void createAppointment(AppointmentCreateDTO dto);

    /** 查询当前用户预约 */
    List<AppointmentVO> listMyAppointments();

    /** 取消预约 */
    void cancelAppointment(Long appointmentId);
}
