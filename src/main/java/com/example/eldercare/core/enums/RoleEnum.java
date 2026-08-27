package com.example.eldercare.core.enums;

import lombok.Getter;

/**
 * 系统内置角色枚举 (严格对齐 RBAC 数据库 role_code)
 */
@Getter
public enum RoleEnum {

    /**
     * 系统管理员（拥有后台所有特权）
     */
    ADMIN("ADMIN", "系统管理员"),

    /**
     * 社区会员/老人（拥有移动端会员功能权限）
     */
    MEMBER("MEMBER", "社区会员");

    private final String code;
    private final String description;

    RoleEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }
}