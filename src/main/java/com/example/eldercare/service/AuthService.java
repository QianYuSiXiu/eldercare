package com.example.eldercare.service;

import com.example.eldercare.core.dto.RefreshTokenDTO;
import com.example.eldercare.core.dto.UserLoginDTO;
import com.example.eldercare.core.vo.TokenVO;
import com.example.eldercare.core.vo.UserVO;

public interface AuthService {
    // 账号密码登陆
    TokenVO login(UserLoginDTO dto);

    // 使用Refresh Token无感换取新的 Access Token
    TokenVO refresh(RefreshTokenDTO dto);

    // 主动注销登出
    void logout(String authorizationHeader);

    // 获取当前登陆人的详细信息
    UserVO getCurrentUserInfo();

}
