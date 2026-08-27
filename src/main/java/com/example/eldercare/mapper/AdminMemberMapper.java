package com.example.eldercare.mapper;

import com.example.eldercare.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 管理端。管理会员的mapper持久层
 * */
@Mapper
public interface AdminMemberMapper {
    /** 多条件模糊分页查询会员列表（role = "MEMBER"） */
    List<User> selectMembers(
            @Param("phone") String phone,
            @Param("realName") String realName,
            @Param("memberLevel") String memberLevel,
            @Param("status") String status
    );

    /** 更新会员状态 */
    int updateStatus(
            @Param("id") Long id, @Param("status") String status);

    /** 更新会员等级 */
    int updateMemberLevel(
            @Param("id") Long id, @Param("memberLevel") String memberLevel);

}
