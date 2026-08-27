package com.example.eldercare.admin.vo;

import lombok.Data;

import java.io.Serializable;

/**仪表盘核心运营统计指标 VO
 */
@Data
public class DashboardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**会员总数*/
    private Long memberCount;

    /** 今日新增会员数*/
    private Long todayNewMembers;

    /** 今日体检预约数*/
    private Long todayAppointments;

    /*** 今日活动报名数*/
    private Long todayActivityRegistrations;

    /** 待完成预约数（状态为 待确认 或 已确认）*/
    private Long pendingAppointments;
}