package com.example.eldercare.admin.service;

import com.example.eldercare.admin.dto.SaveSysDictDTO;
import com.example.eldercare.entity.SysDict;

import java.util.List;

public interface SysDictAdminService {

    List<SysDict> list(String dictType);

    SysDict getById(Long id);

    SysDict add(SaveSysDictDTO dto);

    SysDict update(Long id, SaveSysDictDTO dto);

    void delete(Long id);
}
