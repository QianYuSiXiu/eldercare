package com.example.eldercare.admin.service;

import com.example.eldercare.admin.vo.AdminAppointmentSlotVO;
import com.example.eldercare.admin.dto.BatchCreateSlotsDTO;
import java.time.LocalDate;
import java.util.List;

/**
 * 时段管理业务层实现
 * */
public interface AppointmentSlotAdminService {

    List<AdminAppointmentSlotVO> list(Long packageId, LocalDate appointDate);

    void batchCreate(BatchCreateSlotsDTO dto);

    void delete(Long id);
}