package com.example.eldercare.core.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区活动展示对象
 * */
@Data
public class ActivityVO {
    private static final long serialVersionUID = 1L;
    /** 活动id*/
    private Long id;
    /** 活动标题 */
    private String title;
    /** 封面*/
    private String coverUrl;
    /** 活动内容 */
    private String content;
    /** 开始报名时间*/
    private LocalDateTime registrationStartTime;
    /** 结束报名时间*/
    private LocalDateTime registrationEndTime;
    /** 活动开始时间*/
    private LocalDateTime activityStartTime;
    /** 活动结束时间*/
    private LocalDateTime activityEndTime;
    /** 人数上仙 */
    private Integer maxParticipants;
    /** 当前报名人数 */
    private Integer currentParticipants;
    /** 活动状态 */
    private String status;
}
