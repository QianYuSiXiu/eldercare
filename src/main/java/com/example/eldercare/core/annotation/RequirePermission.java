package com.example.eldercare.core.annotation;
/**
 * 细粒度权限点控制注解
 * */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
public @interface RequirePermission {
    /** 需要具备的权限编码(如 admin:assessment:manage）  */
    String[] value() default {};
}

