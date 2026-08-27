package com.example.eldercare.core.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码安全加密与对比工具类
 * 基于BCrypt算法实现单项带盐哈希
 * */

public class PasswordUtil {
    // 默认强度因子为10（迭代2的十次方次 1024）
    // 线程安全且无状态，全局单例复用即可
    private static final BCryptPasswordEncoder ENCODER =
            new BCryptPasswordEncoder();

    /**
     * 对原始明文密码进行 BCrypt 加密
     * @param rawPassword 原始明文密码
     * @return 60 位的 BCrypt 密文
     */
    public static String encode(String rawPassword){
        if(rawPassword == null)
            return null;
        // 每次调用内部会自动生成随机 Salt，
        // 并结合明文执行 1024 次 Blowfish 哈希计算，最终拼装成 60 位密文
        return ENCODER.encode(rawPassword);
    }

    /**
     * 校验明文密码与已存储的密文是否匹配
     * @param rawPassword     原始明文密码
     * @param encodedPassword 数据库中存储的 60 位 BCrypt 密文
     * @return 匹配成功返回 true，否则返回 false
     */
    public static boolean matches(String rawPassword,String encodedPassword){
        if(rawPassword == null || encodedPassword == null)
            return false;
        // 自动从 `encodedPassword` 前 29 个字符中提取 Salt，
        // 使用该 Salt 对输入的 `rawPassword` 重复相同的哈希运算，最后比对哈希值
        // 故而无需反解密文即可验证密码正确性
        return ENCODER.matches(rawPassword, encodedPassword);
    }

}
