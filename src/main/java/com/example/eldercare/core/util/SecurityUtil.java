package com.example.eldercare.core.util;


import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.enums.RoleEnum;
import com.example.eldercare.core.exception.BusinessException;

/**
 * 安全会话辅助工具类
 * */
public class SecurityUtil {
    /**
     * 获取当前登陆人ID（若未登录则抛出401异常）
     * */
    public static Long getRequireUserId(){
        Long userId = UserContext.getUserId();
        if(userId == null){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }

    /**
     * 判断当前操作人是否为管理员
     * */
    public static boolean isAdmin(){
        String role = UserContext.getRole();
        return RoleEnum.ADMIN.getCode().equalsIgnoreCase(role);
    }
}
