package com.example.eldercare.mapper;

import com.example.eldercare.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserRoleMapper {
    UserRole selectById(Long id);
}
