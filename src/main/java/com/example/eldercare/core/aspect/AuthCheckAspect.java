package com.example.eldercare.core.aspect;

import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.enums.RoleEnum;
import com.example.eldercare.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 权限与劫色切面拦截器
 * 在Controller 方法执行前校验当前登陆人是否具备足够的权限/角色
 * */

@Slf4j
@Aspect
@Component
@Order(1)   // 确保在普通业务切面前执行，值越小优先级越高
@RequiredArgsConstructor
public class AuthCheckAspect {
    @Before("@within(com.example.eldercare.core.annotation.RequireRole) " +
            "|| @annotation(com.example.eldercare.core.annotation.RequireRole)")
    // @Before 是 Spring AOP 中的前置通知注解，意思是：在目标方法执行之前，先执行被标注的方法
    // 触发时机：在任何被 @RequireRole 标注的类或方法执行之前，先调用 checkRole() 进行权限校验。
    // 括号里的内容是切点表达式，定义"拦截哪些方法"
    public void checkRole(JoinPoint joinPoint){
        // 1. 获取当前角色
        String currentRole = UserContext.getRole();
        if(currentRole == null){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        // 超级管理员ADMIN默认拥有所有借口通行权限
        if(RoleEnum.ADMIN.getCode().equalsIgnoreCase(currentRole)){
            return;
        }

        // 2. 解析方法或类上！RequireRole注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequireRole requireRole = method.getAnnotation(RequireRole.class);
        if(requireRole == null){
            requireRole = joinPoint.getTarget().getClass().getAnnotation(RequireRole.class);
        }
        if (requireRole == null){
            return;
        }

        // 3. 匹配角色枚举
        boolean match = false;
        if(requireRole.value().length > 0){
            match = Arrays.stream(requireRole.value()).anyMatch
                    (r -> r.getCode().equalsIgnoreCase(currentRole));
        }

        // 4. 匹配字符串角色列表
        if(!match && requireRole.roles().length > 0){
            match = Arrays.stream(requireRole.roles())
                    .anyMatch(r -> r.equalsIgnoreCase(currentRole));
        }

        // 5. 校验不通过，并直接抛出403Forbidden业务异常
        if(!match){
            log.warn("权限不足被拦截: userId={}, currentRole={}, targetMethod={}",
                    UserContext.getUserId(), currentRole, method.getName());
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }
    @Before("@within(com.example.eldercare.core.annotation.RequirePermission) " +
            "|| @annotation(com.example.eldercare.core.annotation.RequirePermission)")
    public void checkPermission(JoinPoint joinPoint){
        String currentRole = UserContext.getRole();
        if(currentRole == null){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // ADMIN默认具备所有细粒度权限
        if (RoleEnum.ADMIN.getCode().equalsIgnoreCase(currentRole)){
            return;
        }
        // 非管理员，暂无权限点时直接抛出403
        throw new BusinessException(ResultCode.FORBIDDEN);
    }


}
