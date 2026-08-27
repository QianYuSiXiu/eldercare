package com.example.eldercare.core.task;

import com.example.eldercare.entity.PointTransaction;
import com.example.eldercare.mapper.PointTransactionMapper;
import com.example.eldercare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * 积分过期事务
 * 定时任务，在PointTransactionMapper 也要怎加过期处理
 * 在启动类加@EnableScheduling
 * */
@Slf4j
@Component
@RequiredArgsConstructor
public class PointExpirationJob {
    private final PointTransactionMapper pointTransactionMapper;
    private final UserMapper userMapper;

    /** 每天临晨两点定时执行：过期积分清理 */
    @Scheduled(cron = "0 0 2 * * ?")
    public void expirePoints() {
        List<PointTransaction> batches = pointTransactionMapper.selectExpiredBatches();

        for (PointTransaction batch : batches) {
            try {
                expireBatch(batch);
            } catch (Exception e) {
                log.error(
                        "积分过期处理失败，batchId={}",
                        batch.getId(),
                        e
                );
            }
        }
    }

    /** 单个积分批次过期处理
     * 每个批次独立任务
     * */
    @Transactional(rollbackFor = Exception.class)
    public void expireBatch(PointTransaction batch) {
        int amount = batch.getRemainAmount();

        if (amount <= 0) return;

        /** 先将批次剩余积分置 0。*/
        int rows = pointTransactionMapper.expireBatch(batch.getId());
        if (rows != 1) return;

        /** 原子扣减用户余额。*/
        int updateRows =
                userMapper.decreasePoints(batch.getUserId(), amount);

        if (updateRows != 1) throw new IllegalStateException("用户积分余额扣减失败");

        /** 创建过期流水。*/
        PointTransaction transaction = new PointTransaction();
        transaction.setUserId(batch.getUserId());
        transaction.setType("积分过期");
        transaction.setChangeAmount(-amount);
        transaction.setRemainAmount(0);
        transaction.setBatchTxId(batch.getId());
        transaction.setDescription("积分到期自动清除");

        pointTransactionMapper.insert(
                transaction
        );
    }

}
