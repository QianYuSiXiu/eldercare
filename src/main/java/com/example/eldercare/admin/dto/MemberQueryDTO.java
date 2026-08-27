package com.example.eldercare.admin.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 管理端会员列表检索条件
 */
@Data
public class MemberQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String phone;
    private String realName;
    private String memberLevel;
    private String status;

    private Integer pageNum = 1;
    private Integer pageSize = 10;
}