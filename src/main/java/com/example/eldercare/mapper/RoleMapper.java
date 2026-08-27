package com.example.eldercare.mapper;

import com.example.eldercare.entity.Role;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleMapper {
    Role selectById(Long id);
}
