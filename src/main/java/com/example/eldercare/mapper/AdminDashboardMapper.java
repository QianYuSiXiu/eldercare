package com.example.eldercare.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface AdminDashboardMapper {

    /** 统计有效会员总数 (role = 'MEMBER' 且未删除)*/
    long countMembers();

    /** 统计指定时间段内新增的会员数*/
    long countNewMembers(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**统计指定时间段内新增的预约数*/
    long countTodayAppointments(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /** 统计指定时间段内新增的活动报名数*/
    long countTodayActivityRegistrations(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /** 统计待完成体检预约数 (状态为 待确认 或 已确认)*/
    long countPendingAppointments();
}
