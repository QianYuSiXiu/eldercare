package com.example.eldercare.admin.controller;

import com.example.eldercare.admin.service.DashboardService;
import com.example.eldercare.admin.vo.DashboardVO;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端仪表盘控制器
 * 阶段四中的RBAC权限隔离，用
 * @RequireRole(RoleEnum.ADMIN) 仅限管理员访问
 * */
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@RequireRole(RoleEnum.ADMIN)
public class DashboardController {
    private final DashboardService dashboardService;

    /**
     * 获取后台数据大屏概览指标
     * GET http://127.0.0.1:8080/api/admin/dashboard
     * */
    @GetMapping
    public Result<DashboardVO> getDashboard(){
        DashboardVO dashboardVO = dashboardService.getDashboardData();
        return Result.success(dashboardVO);
    }

}
