package com.example.eldercare.api.service.impl;

import com.example.eldercare.api.service.PointService;
import com.example.eldercare.core.enums.PointTypeEnum;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.entity.PointTransaction;
import com.example.eldercare.mapper.PointTransactionMapper;
import com.example.eldercare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointServiceImpl implements PointService {

    private final PointTransactionMapper pointTransactionMapper;
    private final UserMapper userMapper;


    /**
     * 1. 奖励/增加积分（原子增加余额 + 记录 1 年有效期的获得流水批次）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPoints(
            Long userId,
            int amount,
            PointTypeEnum type,
            String description,
            Long refId) {
        if (amount <= 0) {
            throw new BusinessException("增加积分数量必须大于 0");
        }

        // ① 原子增加 user.points 余额
        int rows = userMapper.increasePoints(userId, amount);
        if (rows != 1) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // ② 查询变动后的最新余额
        var user = userMapper.selectById(userId);

        // ③ 记录获得类流水批次（有效期 1 年，remain_amount 初始等于获得量）
        PointTransaction transaction = new PointTransaction();
        transaction.setUserId(userId);
        transaction.setType(type.getDescription());
        transaction.setChangeAmount(amount);
        transaction.setBalanceAfter(user.getPoints());
        transaction.setRemainAmount(amount); // 获得类流水：剩余可用额度初始等于获得额度
        transaction.setExpireTime(LocalDateTime.now().plusYears(1)); // 1 年有效期
        transaction.setDescription(description);
        transaction.setRefId(refId);
        transaction.setDeleted(0);

        pointTransactionMapper.insert(transaction);

        log.info("积分增加成功: userId={}, amount=+{}, balanceAfter={}, type={}",
                userId, amount, user.getPoints(), type.getDescription());
    }


    /** FIFO 消费积分 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consume(
            Long userId,
            int amount,
            String type,
            Long refId,
            String description) {
        if (amount <= 0) throw new BusinessException("积分消费数量必须大于 0");

        /**查询用户当前积分。*/
        var user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        if (user.getPoints() < amount) throw new BusinessException("积分不足");

        /**
         * 查询所有可消费积分批次。
         * Mapper 已经按照：create_time ASC排序。
         */
        List<PointTransaction> batches = pointTransactionMapper
                        .selectAvailableBatches(userId);
        int remaining = amount;

        /**
         * 当前 user.points。每消费一个批次后更新。
         */
        int balance = user.getPoints();

        for (PointTransaction batch : batches) {
            if (remaining <= 0) {
                break;
            }

            int available = batch.getRemainAmount();

            int consume = Math.min(available, remaining);

            /**原子扣减批次。*/
            int rows = pointTransactionMapper
                            .decreaseRemainAmount(batch.getId(), consume);
            if (rows != 1) throw new BusinessException("积分批次发生并发变化，请重试");
            remaining -= consume;
            balance -= consume;

            /**
             * 每个被消费的批次产生一条消费流水。
             * change_amount 为负数。batch_tx_id 指向原获得批次。
             */
            PointTransaction consumption = new PointTransaction();
            consumption.setUserId(userId);
            consumption.setType(type);
            consumption.setChangeAmount(-consume);
            consumption.setBalanceAfter(balance);
            consumption.setRemainAmount(0);
            consumption.setExpireTime(null);
            consumption.setBatchTxId(batch.getId());
            consumption.setDescription(description);
            consumption.setRefId(refId);
            consumption.setDeleted(0);
            pointTransactionMapper.insert(consumption);
        }

        /**
         * 理论上前面的 user.points 已经保证足够。
         * 这里再次判断，是为了防止批次数据与余额数据,不一致时继续执行。
         */
        if (remaining > 0) throw new BusinessException("可用积分批次不足");

        /**
         * 最后原子修改 user.points。
         * 注意：不能直接：UPDATE user SET points = points - amount
         * 而应该带上：points >= amount作为最终并发保护。
         */
        int updateRows =
                userMapper.decreasePoints(
                        userId,
                        amount
                );
        if (updateRows != 1) throw new BusinessException("积分扣减失败");

    }



    /** 预约取消时退还积分。*/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(Long userId, Long refId) {
        List<PointTransaction> consumptions =
                pointTransactionMapper.selectConsumptionByRefId(userId, refId);
        if (consumptions.isEmpty()) throw new BusinessException("未找到对应的积分消费记录");
        int refundAmount = 0;

        for (PointTransaction consumption : consumptions) {
            /** 找回原来的积分获得批次。*/
            Long batchId = consumption.getBatchTxId();
            int amount = Math.abs(consumption.getChangeAmount());

            /** 恢复原批次 remain_amount。*/
            int rows = pointTransactionMapper
                            .increaseRemainAmount(batchId, amount);
            if (rows != 1) throw new BusinessException("积分退还失败");


            /** 将消费流水逻辑删除。*/
            int deleteRows =
                    pointTransactionMapper.
                            deleteConsumption(consumption.getId());
            if (deleteRows != 1) throw new BusinessException("积分流水处理失败");
            refundAmount += amount;
        }

        /** 最后恢复 user.points。*/
        int updateRows = userMapper.increasePoints(userId, refundAmount);
        if (updateRows != 1) throw new BusinessException("积分余额恢复失败");
    }


    @Override
    public List<PointTransaction> listTransactions(Long userId) {
        return pointTransactionMapper.selectByUserId(userId);
    }
}