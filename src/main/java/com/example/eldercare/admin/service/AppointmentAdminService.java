package com.example.eldercare.admin.service;

import com.example.eldercare.admin.dto.AppointmentQueryDTO;
import com.example.eldercare.admin.vo.AdminAppointmentVO;
import com.example.eldercare.core.common.PageResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 预约管理业务实现
 * 取消预约时，复用阶段六的
 * `pointService.refund(...)` 与名额释放
 * 保证数据一致性
 * */
public interface AppointmentAdminService {
    PageResult<AdminAppointmentVO> list(AppointmentQueryDTO queryDTO);

    void confirm(Long appointmentId);

    void cancel(Long appointmentId);

    void uploadReport(Long appointmentId, MultipartFile file);
}
