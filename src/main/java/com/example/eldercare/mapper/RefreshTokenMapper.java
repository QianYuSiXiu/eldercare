package com.example.eldercare.mapper;

import com.example.eldercare.entity.RefreshToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RefreshTokenMapper {

    // 根据Token字符串精准查询
    RefreshToken selectByToken(@Param("token") String token);

    // 根据用户ID查询有效Token
    RefreshToken selectByUserId(@Param("userId") Long userId);

    // 插入新的刷新令牌
    int insert(RefreshToken refreshToken);

    // 根据用户ID删除令牌（用于注销或重新登陆时覆盖）
    int deleteByUserId(@Param("userId") Long userId);

    // 根据Token字符串物理删除
    int deleteByToken(@Param("token") String token);


//    RefreshToken selectById(Long id);
}
