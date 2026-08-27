package com.example.eldercare.controller;

import com.example.eldercare.core.annotation.RequireRole;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.RoleEnum;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * RBAC权限隔离测试控制器
 * */
@RestController
@RequestMapping("/api/test/rbac")
public class AuthTestController {
    /**
     * 1. 任何登陆用户（ADMIN或者MEMER）都可以访问
     *
     */
    @GetMapping("/common")
    public Result<String> commonEndpoint() {
        return Result.success("公共业务接口访问成功，当前用户："
                + UserContext.getUserId() + "，角色：" + UserContext.getRole());
    }

    /**
     * 2. 仅限ADMIN访问后台接口
     */
    @GetMapping("/admin-only")
    @RequireRole(RoleEnum.ADMIN)
    public Result<String> adminOnlyEndpoint() {
        return Result.success("管理员特权接口访问成功！允许管理问卷、套餐及配置。");
    }

    /**
     * 3.仅限MEMBER访问的移动端接口
     * */
    @GetMapping("/member-only")
    @RequireRole(RoleEnum.MEMBER)
    public Result<String> memberOnlyEndpoint() {
        return Result.success("会员专属接口访问成功！允许查看个人健康报告及预约。");
    }

}