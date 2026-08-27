package com.example.eldercare.mapper;

import com.example.eldercare.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    /**
     * 1. 根据主键查询未删除的用户
     */
    User selectById(@Param("id") Long id);

    /**
     * 2. 根据手机号精确查询未删除用户（用于登录认证与注册查重）
     */
    User selectByPhone(@Param("phone") String phone);

    /**
     * 3. 插入新用户（注册场景，返回自增主键）
     */
    int insert(User user);

    /**
     * 4. 更新用户个人资料（动态选择性更新）
     */
    int updateProfile(User user);

    /**
     * 5. 修改用户密码
     */
    int updatePassword(
            @Param("id") Long id,
            @Param("password") String password
    );

    /**
     * 6. 原子扣减用户积分（阶段 6.3 核心）
     *
     * @param id     用户 ID
     * @param amount 扣减积分数量
     * @return 影响行数：1 成功，0 代表余额不足或发生并发竞争
     */
    int decreasePoints(
            @Param("id") Long id,
            @Param("amount") Integer amount
    );

    /**
     * 7. 原子增加/退还用户积分（阶段 6.3 核心）
     *
     * @param id     用户 ID
     * @param amount 增加/退还积分数量
     * @return 影响行数
     */
    int increasePoints(
            @Param("id") Long id,
            @Param("amount") Integer amount
    );
}