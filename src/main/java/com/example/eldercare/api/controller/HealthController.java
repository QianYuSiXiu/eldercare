package com.example.eldercare.api.controller;

import com.example.eldercare.api.service.HealthService;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.dto.HealthRecordCreateDTO;
import com.example.eldercare.core.vo.HealthRecordVO;
import com.example.eldercare.core.vo.HealthTrendVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会员健康数据接口
 * */
@RestController
@RequestMapping("/api/member/health")
@RequiredArgsConstructor
public class HealthController {
    private final HealthService healthService;

    /** 新增健康记录 */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody HealthRecordCreateDTO dto){
        healthService.createHealthRecord(dto);
        return Result.success();
    }

    /** 查询当前用户健康历史 */
    @GetMapping
    public Result<List<HealthRecordVO>> list(){
        List<HealthRecordVO> records = healthService.listHealthRecords();
        return Result.success(records);
    }

    /** 查询最近六个月健康趋势 */
    @GetMapping("/trend")
    public Result<List<HealthTrendVO>> trend(){
        List<HealthTrendVO> trend = healthService.getHealthTrend();
        return Result.success(trend);
    }
}
