package com.example.eldercare.core.annotation;

import com.example.eldercare.core.enums.RoleEnum;

import java.lang.annotation.*;

/**
 * 角色访问控制注解
 * 可标注在Controller类或具体方法上
 * */

// 指定这个注解能用在哪里：METHOD → 可以标注在方法上TYPE → 可以标注在类/接口上
@Target({ElementType.METHOD,ElementType.TYPE})  // 可标注在方法或类上
// 指定这个注解生命周期有多长：RUNTIME → 运行时仍然存在，可以通过反射读取到
@Retention(RetentionPolicy.RUNTIME)       // 运行时保留
@Documented       // 生成文档
public @interface RequireRole {
    /** 允许访问的角色列表（满足其中之一就可同行） */
    RoleEnum[] value() default {};

    /** 允许访问的角色字符串编码（支持动态扩展角色） */
    String[] roles() default {};
}
