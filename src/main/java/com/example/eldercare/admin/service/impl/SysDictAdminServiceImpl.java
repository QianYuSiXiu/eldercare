package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.SaveSysDictDTO;
import com.example.eldercare.admin.service.SysDictAdminService;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.SysDict;
import com.example.eldercare.mapper.SysDictMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysDictAdminServiceImpl implements SysDictAdminService {

    private final SysDictMapper sysDictMapper;

    @Override
    public List<SysDict> list(String dictType) {
        // 如果 dictType 为 null 或空白，不强制校验，直接传 null 给 MyBatis 查全量
        String type = (dictType != null && !dictType.trim().isEmpty()) ? dictType.trim() : null;
        return sysDictMapper.selectList(type);
    }

    @Override
    public SysDict getById(Long id) {
        SysDict dict = sysDictMapper.selectById(id);
        if (dict == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "字典项不存在");
        }
        return dict;
    }

    @Override
    public SysDict add(SaveSysDictDTO dto) {
        String dictType = normalizeType(dto.getDictType());
        String dictCode = normalizeCode(dto.getDictCode());
        String dictName = normalizeName(dto.getDictName());

        if (sysDictMapper.selectByTypeAndCode(dictType, dictCode) != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该字典编码已存在");
        }

        SysDict entity = new SysDict();
        entity.setDictType(dictType);
        entity.setDictCode(dictCode);
        entity.setDictName(dictName);
        entity.setDictValue(dto.getDictValue());
        entity.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        entity.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        entity.setRemark(dto.getRemark());

        int rows = sysDictMapper.insert(entity);
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典新增失败");
        }
        return getById(entity.getId());
    }

    @Override
    public SysDict update(Long id, SaveSysDictDTO dto) {
        SysDict existing = getById(id);
        String dictType = normalizeType(dto.getDictType());
        String dictCode = normalizeCode(dto.getDictCode());
        String dictName = normalizeName(dto.getDictName());

        SysDict keyCheck = sysDictMapper.selectByTypeAndCode(dictType, dictCode);
        if (keyCheck != null && !keyCheck.getId().equals(id)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该字典编码已存在");
        }

        existing.setDictType(dictType);
        existing.setDictCode(dictCode);
        existing.setDictName(dictName);
        existing.setDictValue(dto.getDictValue());
        existing.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        existing.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        existing.setRemark(dto.getRemark());

        int rows = sysDictMapper.update(existing);
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典更新失败");
        }
        return getById(id);
    }

    @Override
    public void delete(Long id) {
        getById(id);
        int rows = sysDictMapper.deleteById(id);
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典删除失败");
        }
    }

    private String normalizeType(String dictType) {
        if (dictType == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典类型不能为空");
        }
        String value = dictType.trim();
        if (value.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典类型不能为空");
        }
        return value;
    }

    private String normalizeCode(String dictCode) {
        if (dictCode == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典编码不能为空");
        }
        String value = dictCode.trim();
        if (value.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典编码不能为空");
        }
        return value;
    }

    private String normalizeName(String dictName) {
        if (dictName == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典名称不能为空");
        }
        String value = dictName.trim();
        if (value.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "字典名称不能为空");
        }
        return value;
    }
}
