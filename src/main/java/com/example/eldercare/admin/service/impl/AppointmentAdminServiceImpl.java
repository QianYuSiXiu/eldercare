package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.AppointmentQueryDTO;
import com.example.eldercare.admin.service.AppointmentAdminService;
import com.example.eldercare.admin.service.ReportStorageService;
import com.example.eldercare.admin.vo.AdminAppointmentVO;
import com.example.eldercare.api.service.PointService;
import com.example.eldercare.core.common.PageResult;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.Appointment;
import com.example.eldercare.mapper.AppointmentMapper;
import com.example.eldercare.mapper.AppointmentSlotMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentAdminServiceImpl implements AppointmentAdminService {

    private final AppointmentMapper appointmentMapper;
    private final AppointmentSlotMapper appointmentSlotMapper;
    private final PointService pointService;
    private final ReportStorageService reportStorageService;

    @Override
    public PageResult<AdminAppointmentVO> list(AppointmentQueryDTO queryDTO) {
        int pageNum = (queryDTO.getPageNum() == null || queryDTO.getPageNum() < 1) ? 1 : queryDTO.getPageNum();
        int pageSize = (queryDTO.getPageSize() == null || queryDTO.getPageSize() < 1) ? 10 : Math.min(queryDTO.getPageSize(), 100);

        PageHelper.startPage(pageNum, pageSize);
        List<AdminAppointmentVO> list = appointmentMapper.selectAdminAppointments(
                queryDTO.getPhone(),
                queryDTO.getRealName(),
                queryDTO.getPackageId(),
                queryDTO.getAppointDate(),
                queryDTO.getStatus()
        );

        PageInfo<AdminAppointmentVO> pageInfo = new PageInfo<>(list);
        return new PageResult<>(
                pageInfo.getTotal(),
                list,
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getPages()
        );
    }

    @Override
    public void confirm(Long appointmentId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "预约记录不存在");
        }
        if (!"待确认".equals(appointment.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "当前预约状态不可执行确认操作");
        }

        int rows = appointmentMapper.updateStatus(appointmentId, "已确认");
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "预约确认失败");
        }
        log.info("管理员确认了体检预约: appointmentId={}", appointmentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long appointmentId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "预约记录不存在");
        }
        if (!"待确认".equals(appointment.getStatus()) && !"已确认".equals(appointment.getStatus())) {
            throw new BusinessException(ResultCode.APPOINTMENT_CANNOT_CANCEL);
        }

        // 1. 🌟 复用阶段六积分退还：按原获得批次精确还原
        pointService.refund(appointment.getUserId(), appointmentId);

        // 2. 释放时段名额
        int decrementRows = appointmentSlotMapper.decrementCurrentCount(appointment.getSlotId());
        if (decrementRows != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "时段名额释放失败");
        }

        // 3. 将状态置为 '已取消'
        int cancelRows = appointmentMapper.updateStatus(appointmentId, "已取消");
        if (cancelRows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "取消预约失败");
        }

        log.info("管理员取消了体检预约并完成退款与名额释放: appointmentId={}, userId={}",
                appointmentId, appointment.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadReport(Long appointmentId, MultipartFile file) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "预约记录不存在");
        }
        if ("已取消".equals(appointment.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "已取消的预约不可上传报告");
        }

        // 1. 保存物理 PDF 文件到本地磁盘
        String reportPath = reportStorageService.store(file);

        // 2. 更新数据库记录并自动置为 '已完成'
        int rows = appointmentMapper.updateReportInfo(
                appointmentId,
                reportPath,
                file.getOriginalFilename(),
                LocalDateTime.now(),
                UserContext.getUserId()
        );

        if (rows != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "报告信息写入数据库失败");
        }

        log.info("体检报告上传成功且预约已完成: appointmentId={}, reportPath={}, originalName={}",
                appointmentId, reportPath, file.getOriginalFilename());
    }
}