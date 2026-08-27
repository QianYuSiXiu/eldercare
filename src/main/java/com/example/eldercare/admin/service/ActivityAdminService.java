package com.example.eldercare.admin.service;

import com.example.eldercare.admin.dto.ActivityCreateDTO;
import com.example.eldercare.admin.dto.ActivityUpdateDTO;
import com.example.eldercare.admin.vo.ActivityRegistrationVO;
import com.example.eldercare.entity.CommunityActivity;

import java.util.List;

/**
 * 管理员 管理活动
 * */
public interface ActivityAdminService {

    /** 获取活动列表 */
    List<CommunityActivity> list();

    /** 根据id获取活动信息 */
    CommunityActivity getById(Long id);

    /** 创建活动 */
    void create(ActivityCreateDTO dto);

    /** 更新活* */
    void update(Long id, ActivityUpdateDTO dto);

    /** 删除活动 */
    void delete(Long id);

    /** 获取活动报名列表*/
    List<ActivityRegistrationVO> listRegistrations(Long activityId);
}