package com.example.eldercare.mapper;

import com.example.eldercare.admin.vo.AdminAppointmentVO;
import com.example.eldercare.core.vo.AppointmentVO;
import com.example.eldercare.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AppointmentMapper {
    /** 根据ID查询预约 */
    Appointment selectById(Long id);
    /** 查询当前用户预约记录*/
    List<AppointmentVO> selectMyAppointments(@Param("userId") Long userId);
    /** 新增预约 */
    int insert(Appointment appointment);
    /** 取消预约，只能修改允许取消的状态的预约才能取消*/
    int cancel(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 管理端 4 表联查多条件预约列表
     */
    List<AdminAppointmentVO> selectAdminAppointments(
            @Param("phone") String phone,
            @Param("realName") String realName,
            @Param("packageId") Long packageId,
            @Param("appointDate") LocalDate appointDate,
            @Param("status") String status
    );

    /**
     * 管理端更新预约状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 上传体检报告并自动将状态置为 '已完成'
     */
    int updateReportInfo(
            @Param("id") Long id,
            @Param("reportUrl") String reportUrl,
            @Param("originalFilename") String originalFilename,
            @Param("reportUploadTime") LocalDateTime reportUploadTime,
            @Param("uploadAdminId") Long uploadAdminId
    );
}
