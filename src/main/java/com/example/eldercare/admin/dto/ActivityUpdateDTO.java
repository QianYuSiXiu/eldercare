package com.example.eldercare.admin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 修改活动
 * 封装更新活动的请求参数
 * */
@Data
public class ActivityUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "活动标题不能为空")
    private String title;

    private String coverUrl;

    @NotBlank(message = "活动内容不能为空")
    private String content;

    @NotNull(message = "报名开始时间不能为空")
    private LocalDateTime registrationStartTime;

    @NotNull(message = "报名结束时间不能为空")
    private LocalDateTime registrationEndTime;

    @NotNull(message = "活动开始时间不能为空")
    private LocalDateTime activityStartTime;

    @NotNull(message = "活动结束时间不能为空")
    private LocalDateTime activityEndTime;

    @NotNull(message = "最大报名人数不能为空")
    @Min(value = 1, message = "最大报名人数必须大于0")
    private Integer maxParticipants;
}