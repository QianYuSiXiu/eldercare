package com.example.eldercare.core.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当前登陆用户信息上下文(基于 ThreadLocal 实现)
 * 用于在同一请求线程的任意位置获取当前操作人的ID，手机号和角色
 * */

public class UserContext {
    private static final ThreadLocal<CurrentUserInfo> USER_HOLDER =
            new ThreadLocal<>();

    // 设置当前登陆人信息
    public static void set(CurrentUserInfo userInfo) {
        USER_HOLDER.set(userInfo);
    }

    // 获取当前登陆人信息
    public static CurrentUserInfo get(){
        return USER_HOLDER.get();
    }

    // 获取当前登陆人ID
    public static Long getUserId(){
        CurrentUserInfo info = USER_HOLDER.get();
        return info != null ? info.getId() : null;
    }

    // 获取登陆人的角色编码
    public static String getRole(){
        CurrentUserInfo info = USER_HOLDER.get();
        return info != null ? info.getRole() : null;
    }

    // 清理ThreadLocal，防止Tomcat线程池复用引发内存泄露与数据污染
    public static void clear(){
        USER_HOLDER.remove();
    }




    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentUserInfo{
        private Long id;
        private String phone;
        private String role;
    }
}
