package com.example.eldercare.admin.service;

import com.example.eldercare.admin.dto.UpdateConfigDTO;
import com.example.eldercare.admin.vo.SysConfigVO;

import java.util.List;

/**
 * 系统配置模块
 */
public interface ConfigAdminService {

    List<SysConfigVO> list();

    SysConfigVO getByKey(String key);

    void update(String key, UpdateConfigDTO dto);
}