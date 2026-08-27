package com.example.eldercare.mapper;

import com.example.eldercare.entity.RolePermission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RolePermissionMapper {
    RolePermission selectById(Long id);
}
