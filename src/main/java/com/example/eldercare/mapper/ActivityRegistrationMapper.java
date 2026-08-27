package com.example.eldercare.mapper;

import com.example.eldercare.core.vo.ActivityRegistrationVO;
import com.example.eldercare.entity.ActivityRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ActivityRegistrationMapper {
    /** 根据用户和活动查询报名记录 */
    ActivityRegistration selectByUserAndActivity(
            @Param("userId") Long userId,
            @Param("activityId") Long activityId
    );

    /** 新增报名记录 */
    int insert(ActivityRegistration registration);

    /** 取消报名 */
    int cancelRegistration(
            @Param("userId") Long userId,
            @Param("activityId") Long activityId
    );


    /** 查询当前用户报名活动*/
    List<ActivityRegistrationVO> selectMyActivities(
            @Param("userId") Long userId
    );

}
