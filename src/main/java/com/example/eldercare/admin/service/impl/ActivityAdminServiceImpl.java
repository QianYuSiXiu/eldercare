package com.example.eldercare.admin.service.impl;

import com.example.eldercare.admin.dto.ActivityCreateDTO;
import com.example.eldercare.admin.dto.ActivityUpdateDTO;
import com.example.eldercare.admin.service.ActivityAdminService;
import com.example.eldercare.admin.vo.ActivityRegistrationVO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.CommunityActivity;
import com.example.eldercare.mapper.AdminActivityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 业务要点：
 * 严格校验时间顺序
 * （报名开始时间 $<$ 报名结束时间 $<$ 活动开始时间 $<$ 活动结束时间）
 * */
@Service
@RequiredArgsConstructor
public class ActivityAdminServiceImpl implements ActivityAdminService {
    private final AdminActivityMapper activityMapper;


    @Override
    public List<CommunityActivity> list() {
        return activityMapper.selectList();
    }

    @Override
    public CommunityActivity getById(Long id) {
        CommunityActivity activity = activityMapper.selectById(id);
        if (activity == null) throw new BusinessException(
                ResultCode.NOT_FOUND,"活动不存在");
        return activity;
    }

    /** 创建活动 */
    @Override
    public void create(ActivityCreateDTO dto) {
        validateTime(
                dto.getRegistrationStartTime(), dto.getRegistrationEndTime(),
                dto.getActivityStartTime(), dto.getActivityEndTime()
        );
        int rows = activityMapper.insert(dto);
        if(rows != 1) throw new BusinessException(
                ResultCode.BAD_REQUEST, "活动创建失败");
    }
    // 更新活动
    @Override
    public void update(Long id, ActivityUpdateDTO dto) {
        getById(id); // 先要校验修改的活动是否存在
        validateTime(dto.getRegistrationStartTime(), dto.getRegistrationEndTime(),
                dto.getActivityStartTime(), dto.getActivityEndTime());
        int rows = activityMapper.update(id,dto);
        if(rows != 1) throw new BusinessException(
                ResultCode.BAD_REQUEST, "活动修改失败");
    }

    // 删除活动
    @Override
    public void delete(Long id) {
        getById(id);
        int rows = activityMapper.delete(id);
        if (rows != 1) throw new BusinessException(
                ResultCode.BAD_REQUEST, "活动删除失败");
    }

    // 活动报名列表
    @Override
    public List<ActivityRegistrationVO> listRegistrations(Long activityId) {
        getById(activityId);
        return activityMapper.selectRegistrations(activityId);
    }

    /**
     * 通用活动时间逻辑校验方法
     */
    private void validateTime(
            LocalDateTime regStart,LocalDateTime regEnd,
            LocalDateTime actStart,LocalDateTime actEnd) {
        if(!regStart.isBefore(regEnd)){
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,"报名时间必须早于报名结束时间");
        }

        if(!regEnd.isBefore(actStart)){
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,"报名结束时间必须早于活动开始时间");
        }

        if (!actStart.isBefore(actEnd)){
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,"活动开始时间必须早于活动结束时间");
        }
    }
}
