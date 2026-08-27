package com.example.eldercare.mapper;

import com.example.eldercare.entity.SysDict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysDictMapper {

    List<SysDict> selectList(@Param("dictType") String dictType);

    SysDict selectById(@Param("id") Long id);

    SysDict selectByTypeAndCode(@Param("dictType") String dictType, @Param("dictCode") String dictCode);

    int insert(SysDict sysDict);

    int update(SysDict sysDict);

    int deleteById(@Param("id") Long id);
}
