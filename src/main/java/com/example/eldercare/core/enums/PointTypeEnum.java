package com.example.eldercare.core.enums;

import lombok.Getter;

/**
 * 积分变动业务类型枚举
 */
@Getter
public enum PointTypeEnum {

    REGISTER_BONUS("新用户注册", true),
    ACTIVITY_CHECK_IN("活动签到", true),
    ASSESSMENT_COMPLETE("健康评测完成", true),
    ADMIN_INCREASE("管理员调增", true),
    APPOINTMENT_REFUND("预约取消退还", true),

    APPOINTMENT_CONSUME("体检预约", false),
    ADMIN_DECREASE("管理员扣减", false),
    POINT_EXPIRED("积分过期", false);

    /**
     * 业务描述（对应 point_transaction 表中的 type 字段值）
     */
    private final String description;

    /**
     * 是否为正向获得类（true: 获得增加, false: 消费扣除）
     */
    private final boolean isIncome;

    PointTypeEnum(String description, boolean isIncome) {
        this.description = description;
        this.isIncome = isIncome;
    }
}