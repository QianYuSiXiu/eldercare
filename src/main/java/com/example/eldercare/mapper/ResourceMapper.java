package com.example.eldercare.mapper;

import com.example.eldercare.entity.Resource;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ResourceMapper {
    Resource selectById(Long id);
}
