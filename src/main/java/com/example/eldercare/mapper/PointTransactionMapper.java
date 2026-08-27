package com.example.eldercare.mapper;

import com.example.eldercare.entity.PointTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PointTransactionMapper {
    /** 查询当前用户可消费的积分批次
     * FIFO 最早获得的积分优先消费
     * */
    List<PointTransaction> selectAvailableBatches(@Param("userId") Long userId);

    /** 减少某个积分获得批次的剩余金额  */
    int decreaseRemainAmount(
            @Param("id") Long id,@Param("amount") Integer amount);

    /** 新增积分流水 */
    int insert(PointTransaction pointTransaction);

    /** 查询指定预约生产的消费流水 */
    List<PointTransaction> selectConsumptionByRefId(
            @Param("userId") Long userId, @Param("refId") Long refId
    );

    /** 取消预约时逻辑删除消费流水 */
    int deleteConsumption(@Param("id") Long id);

    /** 退还原积分批次*/
    int increaseRemainAmount(
            @Param("id") Long id,
            @Param("amount") Integer amount
    );

    /** 查询用户所有积分流水 */
    List<PointTransaction> selectByUserId(
            @Param("userId") Long userId
    );

    /** 积分过期处理 */
    List<PointTransaction> selectExpiredBatches();

    int expireBatch(@Param("id") Long id);
}
