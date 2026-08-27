package com.example.eldercare.api.service.impl;

import com.example.eldercare.api.service.ActivityService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.vo.ActivityRegistrationVO;
import com.example.eldercare.core.vo.ActivityVO;
import com.example.eldercare.entity.ActivityRegistration;
import com.example.eldercare.entity.CommunityActivity;
import com.example.eldercare.mapper.ActivityRegistrationMapper;
import com.example.eldercare.mapper.CommunityActivityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final CommunityActivityMapper communityActivityMapper;
    private final ActivityRegistrationMapper activityRegistrationMapper;

    @Override
    public List<ActivityVO> listActivities() {
        List<CommunityActivity> activities =
                communityActivityMapper.selectAvailableActivities();
        return activities.stream().map(activity -> {
            ActivityVO vo = new ActivityVO();
            BeanUtils.copyProperties(activity,vo);
            return vo;
        }).toList();
    }

    @Override
    public ActivityVO getActivity(Long activityId) {
        CommunityActivity activity =
                communityActivityMapper.selectById(activityId);
        if(activity == null){
            throw new BusinessException("活动不存在");
        }
        ActivityVO vo = new ActivityVO();
        BeanUtils.copyProperties(activity,vo);
        return vo;
    }

    /** 活动报名
     * 操作包含： 怎加当前活动人数，创建报名记录
     * 两个操作必须同时成功
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(Long activityId) {
        Long userId = UserContext.getUserId();
        if(userId == null) throw new BusinessException("用户未登录");
        /** 第一步：检查活动是否存在 */
        CommunityActivity activity = communityActivityMapper.selectById(activityId);
        if(activity == null) throw new BusinessException("活动不存在");

        /** 第二步： 判断用户是否已经报名
         * 用户给用户友好的错误提示
         * 最终数据库唯一索引仍然负责兜底
         * */
        ActivityRegistration exists = activityRegistrationMapper
                .selectByUserAndActivity(userId, activityId);
        if (exists != null) throw new BusinessException("您已报名该活动");

        /** 第三步：原子怎加报名活动人数 */
        int rows = communityActivityMapper.incrementParticipants(activityId);
        if(rows != 1) throw new BusinessException("活动已满或者当前不可报名");

        /** 第四步：创建报名记录 */
        ActivityRegistration registration = new ActivityRegistration();
        registration.setUserId(userId);
        registration.setActivityId(activityId);
        registration.setCheckInStatus("未签到");
        registration.setDeleted(0);

        try {
            int insertRows = activityRegistrationMapper.insert(registration);
            if(insertRows != 1) throw new BusinessException("报名失败");
        } catch (BusinessException be){
            throw be;
        } catch (Exception e){
            String message = e.getMessage() == null ? "" : e.getMessage();
            if (message.contains("Duplicate entry") || message.contains("uk_user_activity")) {
               throw new BusinessException("您已报名该活动");
            }
            throw new BusinessException("活动报名失败");
        }
    }
    /** 取消报名 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRegistration(Long activityId) {
        Long userId = UserContext.getUserId();
        if(userId == null) throw new BusinessException("用户未登录");

        /** 先逻辑删除报名记录 */
        int rows = activityRegistrationMapper
                .cancelRegistration(userId, activityId);
        if(rows != 1) throw new BusinessException("您尚未报名该活动");
        /** 再减少当前活动人数 */
        int updateRows = communityActivityMapper
                .decrementParticipants(activityId);
        if(updateRows != 1) throw new BusinessException("取消报名失败");
    }

    @Override
    public List<ActivityRegistrationVO> listMyActivities() {
        Long userId = UserContext.getUserId();
        if (userId == null) throw new BusinessException("用户未登录");
        return activityRegistrationMapper.selectMyActivities(userId);
    }
}
