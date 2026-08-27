package com.example.eldercare.mapper;

import com.example.eldercare.admin.vo.SysConfigVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 系统配置模块
 * */
@Mapper
public interface ConfigMapper {

    List<SysConfigVO> selectList();

    SysConfigVO selectByKey(
            @Param("key") String key
    );

    int updateByKey(
            @Param("key") String key,
            @Param("value") String value
    );
}