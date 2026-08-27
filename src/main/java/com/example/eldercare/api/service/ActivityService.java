package com.example.eldercare.api.service;

import com.example.eldercare.core.vo.ActivityRegistrationVO;
import com.example.eldercare.core.vo.ActivityVO;

import java.util.List;

public interface ActivityService {
    /** 查询当前可报名的活动 */
    List<ActivityVO> listActivities();

    /** 查询活动详情 */
    ActivityVO getActivity(Long activityId);

    /** 报名活动 */
    void register(Long activityId);

    /** 取消报名 */
    void cancelRegistration(Long activityId);

    /** 查询“我的活动” */
    List<ActivityRegistrationVO> listMyActivities();
}
