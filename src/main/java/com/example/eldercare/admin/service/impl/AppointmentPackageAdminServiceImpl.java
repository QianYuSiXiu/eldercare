package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.vo.AdminAppointmentPackageVO;
import com.example.eldercare.admin.dto.AppointmentPackageCreateDTO;
import com.example.eldercare.admin.dto.AppointmentPackageUpdateDTO;
import com.example.eldercare.admin.service.AppointmentPackageAdminService;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.AppointmentPackage;
import com.example.eldercare.mapper.AppointmentPackageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentPackageAdminServiceImpl implements AppointmentPackageAdminService {

    private final AppointmentPackageMapper appointmentPackageMapper;

    /** 查询套餐列表*/
    @Override
    public List<AdminAppointmentPackageVO> list() {
        return appointmentPackageMapper.selectEnabledPackages().stream()
                .map(item -> {
                    AdminAppointmentPackageVO vo = new AdminAppointmentPackageVO();
                    BeanUtils.copyProperties(item, vo);
                    return vo;
                })
                .toList();
    }

    /** 查询套餐详情*/
    @Override
    public AdminAppointmentPackageVO getById(Long id) {
        AppointmentPackage entity = appointmentPackageMapper.selectById(id);
        if (entity == null) throw  new BusinessException(
                ResultCode.NOT_FOUND, "套餐不存在");
        AdminAppointmentPackageVO vo = new AdminAppointmentPackageVO();
        BeanUtils.copyProperties(entity,vo);
        return vo;
    }

    /** 创建套餐*/
    @Override
    public void create(AppointmentPackageCreateDTO dto) {
        AppointmentPackage entity = new AppointmentPackage();
        BeanUtils.copyProperties(dto, entity);

        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus("启用");
        }

        int rows = appointmentPackageMapper.insert(entity);
        if (rows != 1) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "体检套餐创建失败");
        }

    }
    /** 修改套餐*/
    @Override
    public void update(Long id, AppointmentPackageUpdateDTO dto) {
        AppointmentPackage old = appointmentPackageMapper.selectById(id);
        if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "体检套餐不存在");

        AppointmentPackage entity = new AppointmentPackage();
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);

        int rows = appointmentPackageMapper.update(entity);
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "体检套餐修改失败");
        }
    }

    @Override
    /** 删除套餐*/
    public void delete(Long id) {
        AppointmentPackage old = appointmentPackageMapper.selectById(id);
        if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "体检套餐不存在");

        int rows = appointmentPackageMapper.deleteById(id);
        if (rows != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "体检套餐删除失败");
        }
    }
}
