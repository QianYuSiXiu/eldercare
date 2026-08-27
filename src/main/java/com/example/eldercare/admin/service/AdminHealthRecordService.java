package com.example.eldercare.admin.service;

import com.example.eldercare.core.vo.HealthRecordVO;
import com.example.eldercare.core.vo.HealthTrendVO;

import java.util.List;

/**
 * 管理端跨用户查询会员健康档案
 * */
public interface AdminHealthRecordService {
    /** 跨用户查询指定会员的历史健康记录列表 */
    List<HealthRecordVO> listMemberHealthRecords(Long userid);

    /** 跨用户获得指定会员最近六个月的体征走向趋势 */
    List<HealthTrendVO> getMemberHealthTrend(Long userid);
}
