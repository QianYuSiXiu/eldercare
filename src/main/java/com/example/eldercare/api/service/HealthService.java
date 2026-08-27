package com.example.eldercare.api.service;

import com.example.eldercare.core.dto.HealthRecordCreateDTO;
import com.example.eldercare.core.vo.HealthRecordVO;
import com.example.eldercare.core.vo.HealthTrendVO;

import java.util.List;

/**
 * 健康数据业务接口
 * */
public interface HealthService {
    /** 新增健康记录 */
    void createHealthRecord(HealthRecordCreateDTO dto);
    /** 查询当前用户历史健康记录 */
    List<HealthRecordVO> listHealthRecords();
    /** 查询最近六个月健康趋势 */
    List<HealthTrendVO> getHealthTrend();
}
