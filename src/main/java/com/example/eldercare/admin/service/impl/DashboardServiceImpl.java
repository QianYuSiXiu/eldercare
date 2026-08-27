package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.service.DashboardService;
import com.example.eldercare.admin.vo.DashboardVO;
import com.example.eldercare.mapper.AdminDashboardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final AdminDashboardMapper adminDashboardMapper;

    @Override
    public DashboardVO getDashboardData() {
        // 1. 获取今日零点与明日零点，确定今日统计窗口
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        DashboardVO vo = new DashboardVO();

        vo.setMemberCount(adminDashboardMapper.countMembers());
        vo.setTodayNewMembers(adminDashboardMapper.countNewMembers(start, end));
        vo.setTodayAppointments(adminDashboardMapper.countTodayAppointments(start, end));
        vo.setTodayActivityRegistrations(adminDashboardMapper.countTodayActivityRegistrations(start, end));
        vo.setPendingAppointments(adminDashboardMapper.countPendingAppointments());

        return vo;
    }
}
