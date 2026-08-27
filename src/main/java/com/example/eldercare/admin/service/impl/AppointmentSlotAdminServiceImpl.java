package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.BatchCreateSlotsDTO;
import com.example.eldercare.admin.service.AppointmentSlotAdminService;
import com.example.eldercare.admin.vo.AdminAppointmentSlotVO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.AppointmentPackage;
import com.example.eldercare.entity.AppointmentSlot;
import com.example.eldercare.mapper.AppointmentPackageMapper;
import com.example.eldercare.mapper.AppointmentSlotMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 预约时段管理服务实现类（管理后台）
 * 提供预约时段的查询、批量创建和删除功能
 */
@Service
@RequiredArgsConstructor // Lombok注解：自动生成包含final字段的构造函数，实现依赖注入
public class AppointmentSlotAdminServiceImpl implements AppointmentSlotAdminService {

    // 预约时段 Mapper，负责数据库 CRUD 操作
    private final AppointmentSlotMapper appointmentSlotMapper;
    // 体检套餐 Mapper，用于校验套餐是否存在及状态
    private final AppointmentPackageMapper appointmentPackageMapper;

    /**
     * 根据套餐ID和预约日期查询预约时段列表
     * @param packageId   体检套餐ID
     * @param appointDate 预约日期
     * @return 预约时段VO列表（含剩余可预约名额）
     */
    @Override
    public List<AdminAppointmentSlotVO> list(Long packageId, LocalDate appointDate) {
        return appointmentSlotMapper.selectByPackageAndDate(packageId, appointDate).stream().map(slot -> {
            AdminAppointmentSlotVO vo = new AdminAppointmentSlotVO();
            // 将实体属性拷贝到VO对象（BeanUtils基于同名属性自动映射）
            BeanUtils.copyProperties(slot, vo);
            // 计算剩余名额 = 最大人数 - 已预约人数，确保不为负数
            int remaining = slot.getMaxCount() - slot.getCurrentCount();
            vo.setRemainingCount(Math.max(remaining, 0));
            return vo;
        }).toList();
    }

    /**
     * 批量创建预约时段
     * 根据DTO中的日期和时间段列表，为指定套餐创建多个预约时段
     * @param dto 批量创建参数（含套餐ID、日期、时间段列表、每时段容量）
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 事务控制：任何异常都回滚
    public void batchCreate(BatchCreateSlotsDTO dto) {
        // 1. 校验体检套餐是否存在
        AppointmentPackage appointmentPackage = appointmentPackageMapper.selectById(dto.getPackageId());
        if (appointmentPackage == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "体检套餐不存在");
        }
        // 2. 校验套餐状态是否为"启用"，未启用的套餐不允许创建时段
        if (!"启用".equals(appointmentPackage.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "该体检套餐未启用");
        }

        // 3. 遍历时间段列表，逐个创建预约时段
        for (String timeRange : dto.getTimeRanges()) {
            AppointmentSlot slot = new AppointmentSlot();
            slot.setPackageId(dto.getPackageId());   // 关联套餐ID
            slot.setAppointDate(dto.getAppointDate()); // 预约日期
            slot.setTimeRange(timeRange);              // 时间段（如 "09:00-10:00"）
            slot.setMaxCount(dto.getCapacity());       // 最大可预约人数
            slot.setCurrentCount(0);                   // 初始已预约人数为0
            slot.setStatus("可预约");                  // 初始状态为"可预约"

            // 插入数据库，校验影响行数确保写入成功
            int rows = appointmentSlotMapper.insert(slot);
            if (rows != 1) {
                throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "预约时段生成失败");
            }
        }
    }

    /**
     * 删除预约时段
     * 仅允许删除无人预约的时段，已有预约的时段禁止删除
     * @param id 预约时段ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 事务控制：任何异常都回滚
    public void delete(Long id) {
        // 1. 校验时段是否存在
        AppointmentSlot slot = appointmentSlotMapper.selectById(id);
        if (slot == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "预约时段不存在");
        }
        // 2. 核心业务规则：已有预约的时段不允许删除，防止数据不一致
        if (slot.getCurrentCount() > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该时段已有预约，不能删除");
        }

        // 3. 执行删除并验证操作是否成功
        int rows = appointmentSlotMapper.deleteById(id);
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "预约时段删除失败");
        }
    }
}