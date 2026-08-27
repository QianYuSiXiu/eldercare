package com.example.eldercare.mapper;

import com.example.eldercare.core.vo.HealthTrendVO;
import com.example.eldercare.entity.HealthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface HealthRecordMapper {
//    HealthRecord selectById(Long id);
    /** 新增健康记录 */
    int insert(HealthRecord record);

    /** 查询当前用户历史健康记录 */
    List<HealthRecord> selectByUserId(
            @Param("userId") Long userId
    );

    /** 查询最近六个月健康指标统计 */
    List<HealthTrendVO> selectTrend(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /** 查询当前用户最新一条健康记录（按记录时间倒序） */
    HealthRecord selectLatestByUserId(@Param("userId") Long userId);

    /** 查询当前用户最近 N 条健康记录（按记录时间倒序） */
    List<HealthRecord> selectRecentByUserId(
            @Param("userId") Long userId,
            @Param("limit") int limit
    );
}

/**
 * 这里Mapper只负责：数据库访问
 * 不负责： BMI计算。用户身份获取，业务判断
 * 上述内容放到service层
 * */
