package com.example.eldercare.mapper;

import com.example.eldercare.entity.Permission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PermissionMapper {
    Permission selectById(Long id);
}
