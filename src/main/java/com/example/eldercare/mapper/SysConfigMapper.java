package com.example.eldercare.mapper;

import com.example.eldercare.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysConfigMapper {
    SysConfig selectById(Long id);
}
