package com.example.eldercare.mapper;

import com.example.eldercare.entity.HealthGuidance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HealthGuidanceMapper {
    HealthGuidance selectById(Long id);

    /** 新增健康指导（AI 异常提醒联动写入） */
    int insert(HealthGuidance guidance);
}
