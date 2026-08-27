package com.example.eldercare.api.controller;

import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.dto.RefreshTokenDTO;
import com.example.eldercare.core.dto.UserLoginDTO;
import com.example.eldercare.core.vo.TokenVO;
import com.example.eldercare.core.vo.UserVO;
import com.example.eldercare.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证与授权管理控制器
 * */

@RestController
@RequestMapping("/api/auth")  // 认证与授权管理的API接口基础路径
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    /** 1. 用户账号密码登陆 */
    @PostMapping("/login")
    public Result<TokenVO> login(@Valid @RequestBody UserLoginDTO dto){
        TokenVO tokenVO = authService.login(dto);
        return Result.success("登陆成功",tokenVO);
    }

    /** 无感刷新Access Token */
    @PostMapping("/refresh")
    public Result<TokenVO> refresh(@Valid @RequestBody RefreshTokenDTO dto){
        TokenVO tokenVO = authService.refresh(dto);
        return Result.success("令牌刷新成功",tokenVO);
    }

    /** 用户注销登出 */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization",
            required = false) String authHeader){
        authService.logout(authHeader);
        return Result.success("登出成功",null);
    }

    /** 4. 获取当前登陆人详细信息（需携带Access Token） */
    @GetMapping("/me")
    public Result<UserVO> getCurrentUser(){
        UserVO userVO = authService.getCurrentUserInfo();
        return Result.success(userVO);
    }
}
