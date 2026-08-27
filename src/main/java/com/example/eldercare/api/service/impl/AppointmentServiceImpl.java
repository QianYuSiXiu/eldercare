package com.example.eldercare.api.service.impl;

import com.example.eldercare.api.service.AppointmentService;
import com.example.eldercare.api.service.PointService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.dto.AppointmentCreateDTO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.vo.AppointmentPackageVO;
import com.example.eldercare.core.vo.AppointmentSlotVO;
import com.example.eldercare.core.vo.AppointmentVO;
import com.example.eldercare.entity.Appointment;
import com.example.eldercare.entity.AppointmentPackage;
import com.example.eldercare.entity.AppointmentSlot;
import com.example.eldercare.mapper.AppointmentMapper;
import com.example.eldercare.mapper.AppointmentPackageMapper;
import com.example.eldercare.mapper.AppointmentSlotMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 会员体检预约核心业务实现
 * 阶段 6-3：整合积分 FIFO 扣减/退还、名额原子扣减与全局事务一致性
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final AppointmentSlotMapper appointmentSlotMapper;
    private final AppointmentPackageMapper appointmentPackageMapper;
    private final PointService pointService; // 🌟 阶段 6-3 核心注入：统一积分账务服务

    /**
     * 查询指定套餐、指定日期的可预约时段列表
     *
     * @param packageId   套餐 ID
     * @param appointDate 预约日期
     * @return 包含剩余名额计算的 VO 列表
     */
    @Override
    public List<AppointmentPackageVO> listPackages() {
        return appointmentPackageMapper.selectEnabledPackages().stream().map(packageItem -> {
            AppointmentPackageVO vo = new AppointmentPackageVO();
            BeanUtils.copyProperties(packageItem, vo);
            return vo;
        }).toList();
    }

    @Override
    public List<AppointmentSlotVO> listAvailableSlots(Long packageId, LocalDate appointDate) {
        // 1. 校验套餐是否存在且可用
        AppointmentPackage appointmentPackage = appointmentPackageMapper.selectById(packageId);
        if (appointmentPackage == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "体检套餐不存在");
        }
        if (!"启用".equals(appointmentPackage.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "当前体检套餐不可预约");
        }

        // 2. 查询指定日期可预约时段
        List<AppointmentSlot> slots = appointmentSlotMapper.selectAvailableSlots(packageId, appointDate);

        // 3. Entity -> VO（计算剩余名额 remainingCount）
        return slots.stream().map(slot -> {
            AppointmentSlotVO vo = new AppointmentSlotVO();
            BeanUtils.copyProperties(slot, vo);
            int remainingCount = slot.getMaxCount() - slot.getCurrentCount();
            vo.setRemainingCount(Math.max(remainingCount, 0));
            return vo;
        }).toList();
    }

    /**
     * 创建体检预约（核心事务大闭环）
     * 业务流程：业务校验 -> MySQL 行锁原子占位 -> 创建预约记录 -> FIFO 扣减积分流水
     * 任意一步失败，整个事务自动回滚（包括已扣占的名额与积分）
     *
     * @param dto 包含 packageId 与 slotId 的入参
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAppointment(AppointmentCreateDTO dto) {
        // 1. 获取当前登录用户 ID（防水平越权）
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 2. 查询体检套餐
        AppointmentPackage appointmentPackage = appointmentPackageMapper.selectById(dto.getPackageId());
        if (appointmentPackage == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "体检套餐不存在");
        }

        // 3. 校验套餐是否处于启用状态
        if (!"启用".equals(appointmentPackage.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "当前体检套餐不可预约");
        }

        // 4. 查询预约时段
        AppointmentSlot slot = appointmentSlotMapper.selectById(dto.getSlotId());
        if (slot == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "预约时段不存在");
        }

        // 5. 校验套餐与时段归属关系，防止越权拼接参数
        if (!dto.getPackageId().equals(slot.getPackageId())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "预约套餐与预约时段不匹配");
        }

        // 6. 业务层前置状态过滤（非最终并发拦截）
        if (!"可预约".equals(slot.getStatus())) {
            throw new BusinessException(ResultCode.SLOT_FULL, "该时段预约名额已满");
        }

        // 7. 🌟 核心并发控制：执行数据库原子 UPDATE 占用 1 个名额
        int rows = appointmentSlotMapper.incrementCurrentCount(dto.getSlotId());

        // 8. affectedRows == 0 说明在执行瞬时已被其他并发线程抢满
        if (rows != 1) {
            throw new BusinessException(ResultCode.SLOT_FULL);
        }

        // 9. 名额占用成功后，创建预约主记录（产生 appointment.id）
        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setSlotId(dto.getSlotId());
        appointment.setPackageId(dto.getPackageId());
        appointment.setStatus("待确认"); // 状态由服务端严格控制

        int insertRows = appointmentMapper.insert(appointment);
        if (insertRows != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "预约创建失败");
        }

        // 10. 🌟 阶段 6-3 核心整合：扣减积分（基于 FIFO 批次流水，关联 appointment.id）
        Integer price = appointmentPackage.getPrice();
        if (price != null && price > 0) {
            pointService.consume(
                    userId,
                    price,
                    "体检预约",
                    appointment.getId(), // ref_id 关联刚生成的预约 ID，形成账本溯源闭环
                    "体检预约扣除积分（" + appointmentPackage.getName() + "）"
            );
        }

        log.info("体检预约成功: userId={}, appointmentId={}, slotId={}, consumePoints={}",
                userId, appointment.getId(), dto.getSlotId(), price);
    }

    /**
     * 查询当前登录用户的全部预约记录
     *
     * @return 联表封装的 AppointmentVO 列表
     */
    @Override
    public List<AppointmentVO> listMyAppointments() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return appointmentMapper.selectMyAppointments(userId);
    }

    /**
     * 取消体检预约（核心事务大闭环）
     * 业务流程：数据归属校验 -> 状态校验 -> 原批次退还积分 -> 释放预约名额 -> 更新预约为已取消
     *
     * @param appointmentId 预约记录 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelAppointment(Long appointmentId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 1. 查询预约记录
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "预约记录不存在");
        }

        // 2. 校验数据归属（防止恶意取消他人预约）
        if (!userId.equals(appointment.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该预约记录");
        }

        // 3. 校验预约状态是否允许取消
        if (!"待确认".equals(appointment.getStatus()) && !"已确认".equals(appointment.getStatus())) {
            throw new BusinessException(ResultCode.APPOINTMENT_CANNOT_CANCEL);
        }

        // 4. 🌟 阶段 6-3 核心整合：退还积分（按原获得批次精确还原，不延长有效期）
        pointService.refund(userId, appointmentId);

        // 5. 释放预约时段名额（current_count - 1）
        int decrementRows = appointmentSlotMapper.decrementCurrentCount(appointment.getSlotId());
        if (decrementRows != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "预约名额释放失败");
        }

        // 6. 更新预约状态为“已取消”
        int cancelRows = appointmentMapper.cancel(appointmentId, userId);
        if (cancelRows != 1) {
            throw new BusinessException(ResultCode.APPOINTMENT_CANNOT_CANCEL);
        }

        log.info("体检预约取消成功并已退还积分: userId={}, appointmentId={}, slotId={}",
                userId, appointmentId, appointment.getSlotId());
    }
}