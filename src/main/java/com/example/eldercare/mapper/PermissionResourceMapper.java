package com.example.eldercare.mapper;

import com.example.eldercare.entity.PermissionResource;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PermissionResourceMapper {
    PermissionResource selectById(Long id);
}
