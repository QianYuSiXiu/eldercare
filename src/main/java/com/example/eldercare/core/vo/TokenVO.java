package com.example.eldercare.core.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户认证授权令牌响应VO
 * */
@Data
@Builder   // 生成构建器模式的代码
@NoArgsConstructor  // 生成无参构造函数
@AllArgsConstructor  // 生成全参构造函数
public class TokenVO {
    private static final long serialVersionUID = 1L;
    // 访问令牌 ，用于常规业务接口调用，有效期短（2h）
    private String accessToken; // 访问令牌

    // 刷新令牌，专门用于无感置换新的访问令牌，有效期长（7d）
    private String refreshToken; // 刷新令牌

    // 令牌有效期，单位秒
    private Long expiresIn; // 令牌有效期

    // 当前登录用户的基本信息（脱敏展示）
    private UserVO userInfo;
}
