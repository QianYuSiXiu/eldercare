package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.UpdateConfigDTO;
import com.example.eldercare.admin.service.ConfigAdminService;
import com.example.eldercare.admin.vo.SysConfigVO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.mapper.ConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统配置模块
 * */
@Service
@RequiredArgsConstructor
public class ConfigAdminServiceImpl implements ConfigAdminService {

    private final ConfigMapper configMapper;

    @Override
    public List<SysConfigVO> list() {
        return configMapper.selectList();
    }

    @Override
    public SysConfigVO getByKey(String key) {
        SysConfigVO config = configMapper.selectByKey(key);
        if(config == null) throw new BusinessException(
                ResultCode.NOT_FOUND,"配置项不存在");
        return config;
    }

    @Override
    public void update(String key, UpdateConfigDTO dto) {
        getByKey(key); // 确定key存在
        int rows = configMapper.updateByKey(key, dto.getConfigValue());
        if(rows != 1) throw new BusinessException(
                ResultCode.BAD_REQUEST, "配置项更新失败");
    }
}
