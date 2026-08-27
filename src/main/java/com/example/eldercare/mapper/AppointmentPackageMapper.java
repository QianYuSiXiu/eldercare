package com.example.eldercare.mapper;

import com.example.eldercare.entity.AppointmentPackage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AppointmentPackageMapper {
    /** 根据 ID 查询未删除的体检套餐 */
    AppointmentPackage selectById(@Param("id") Long id);

    /** 查询所有可用的体检套餐 */
    List<AppointmentPackage> selectEnabledPackages();


    /**
     * 管理端扩展接口
     * */

    /**
     * 新增套餐
     */
    int insert(AppointmentPackage appointmentPackage);

    /**
     * 修改套餐
     */
    int update(AppointmentPackage appointmentPackage);

    /**
     * 逻辑删除套餐
     */
    int deleteById(
            @Param("id") Long id
    );
}
