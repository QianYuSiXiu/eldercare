package com.example.eldercare.admin.controller;

import com.example.eldercare.admin.service.AdminHealthRecordService;
import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.enums.RoleEnum;
import com.example.eldercare.core.vo.HealthRecordVO;
import com.example.eldercare.core.vo.HealthTrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端的会员健康档案阅读+控制器
 * */
@RestController
@RequestMapping("/api/admin/health-record")
@RequiredArgsConstructor
@RequireRole(RoleEnum.ADMIN)
public class AdminHealthRecordController {
    private final AdminHealthRecordService adminHealthRecordService;

    /**
     * 调阅指定会员的历史健康打卡记录
     * GET /api/admin/health-record/{userId}
     * */
    @GetMapping("/{userId}")
    public Result<List<HealthRecordVO>> list(
            @PathVariable("userId") Long userid
    ){
        List<HealthRecordVO> list =
                adminHealthRecordService.listMemberHealthRecords(userid);
        return Result.success(list);
    }

    /**
     * 调阅指定会员最近 6 个月的健康指标走势
     * GET /api/admin/health-record/{userId}/trend
     */
    @GetMapping("/{userId}/trend")
    public Result<List<HealthTrendVO>> trend(@PathVariable("userId") Long userId) {
        List<HealthTrendVO> trend = adminHealthRecordService.getMemberHealthTrend(userId);
        return Result.success(trend);
    }

}
