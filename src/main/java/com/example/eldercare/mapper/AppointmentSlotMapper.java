package com.example.eldercare.mapper;

import com.example.eldercare.entity.AppointmentSlot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 预约时段管理
 * */

@Mapper
public interface AppointmentSlotMapper {
    /** 根据 ID 查询预约时间段 */
    AppointmentSlot selectById(@Param("id") Long id);

    /** 查询指定套餐 指定日期 课预约的时段*/
    List<AppointmentSlot> selectAvailableSlots(
            @Param("packageId") Long packageId,
            @Param("appointDate") LocalDate appointDate
    );

    /**
     * 原子增加预约人数
     *
     * @return 影响行数
     *         1 = 成功占用一个名额
     *         0 = 没有成功占用
     * */
    int incrementCurrentCount(@Param("slotId") Long slotId);
    /** 取消预约后释放一个名额 */
    int decrementCurrentCount(@Param("slotId") Long slotId);

    /** 管理端新增  */
    /**
     * 管理端查询某套餐某日期下的全量时段
     */
    List<AppointmentSlot> selectByPackageAndDate(
            @Param("packageId") Long packageId,
            @Param("appointDate") LocalDate appointDate
    );
    /** 新增预约时段*/
    int insert(AppointmentSlot slot);

    /** 逻辑删除时段*/
    int deleteById(@Param("id") Long id);


}
