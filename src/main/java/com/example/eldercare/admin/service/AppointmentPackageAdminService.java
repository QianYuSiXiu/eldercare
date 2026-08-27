package com.example.eldercare.admin.service;

import com.example.eldercare.admin.vo.AdminAppointmentPackageVO;
import com.example.eldercare.admin.dto.AppointmentPackageCreateDTO;
import com.example.eldercare.admin.dto.AppointmentPackageUpdateDTO;

import java.util.List;

/**
 * 套餐管理业务层
 * */
public interface AppointmentPackageAdminService {
    List<AdminAppointmentPackageVO> list();

    AdminAppointmentPackageVO getById(Long id);

    void create(AppointmentPackageCreateDTO dto);

    void update(Long id, AppointmentPackageUpdateDTO dto);

    void delete(Long id);
}
