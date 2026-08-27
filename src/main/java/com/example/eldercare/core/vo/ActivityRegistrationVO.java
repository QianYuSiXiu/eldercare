package com.example.eldercare.core.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * “我的活动” 报名信息
 * */
@Data
public class ActivityRegistrationVO {
    private static final long serialVersionUID = 1L;
    /** 报名记录ID*/
    private Long id;
    /** 活动ID*/
    private Long activityId;
    /** 活动标题*/
    private String title;
    /** 活动地点*/
    private String location;

    /** 活动开始时间*/
    private LocalDateTime activityStartTime;
    /** 活动结束时间*/
    private LocalDateTime activityEndTime;
    /** 签到状态*/
    private String checkInStatus;
    /** 签到时间*/
    private LocalDateTime checkInTime;
    /** 报名时间*/
    private LocalDateTime createTime;

}
