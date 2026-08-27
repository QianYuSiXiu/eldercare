package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 新增活动
 * 封装创建活动的请求参数
 * */
@Data
public class ActivityCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 活动标题*/
    @NotBlank(message = "活动标题不能为空")
    private String title;

    /** 封面地址*/
    private String coverUrl;

    /**活动内容*/
    @NotBlank(message = "活动内容不能为空")
    private String content;

    /** 报名开始时间*/
    @NotNull(message = "报名开始时间不能为空")
    private LocalDateTime registrationStartTime;

    /**报名结束时间*/
    @NotNull(message = "报名结束时间不能为空")
    private LocalDateTime registrationEndTime;

    /** 活动开始时间*/
    @NotNull(message = "活动开始时间不能为空")
    private LocalDateTime activityStartTime;

    /*** 活动结束时间*/
    @NotNull(message = "活动结束时间不能为空")
    private LocalDateTime activityEndTime;

    /*** 最大报名人数*/
    @NotNull(message = "最大报名人数不能为空")
    @Min(value = 1, message = "最大报名人数必须大于0")
    private Integer maxParticipants;
}