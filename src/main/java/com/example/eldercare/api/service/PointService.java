package com.example.eldercare.api.service;

import com.example.eldercare.core.enums.PointTypeEnum;
import com.example.eldercare.entity.PointTransaction;

import java.util.List;

public interface PointService {

    /**
     * 消费积分
     * @param userId 用户 ID
     * @param amount 消费数量
     * @param type   业务类型
     * @param refId  业务记录 ID
     * @param description 说明
     */
    void consume(
            Long userId,
            int amount,
            String type,
            Long refId,
            String description
    );

    /**
     * 1. 奖励/增加积分（原子增加余额 + 记录 1 年有效期的获得流水批次）
     *
     * @param userId      用户 ID
     * @param amount      增加积分额度（正数）
     * @param type        变动类型枚举（如：ADMIN_INCREASE、ACTIVITY_CHECK_IN）
     * @param description 业务说明/原因
     * @param refId       关联业务 ID（可为空）
     */
    void addPoints(
            Long userId,
            int amount,
            PointTypeEnum type,
            String description,
            Long refId
    );

    /** 退还指定业务产生的积分*/
    void refund(
            Long userId,
            Long refId
    );

    /** 查询用户积分流水 */
    List<PointTransaction> listTransactions(Long userId);
}