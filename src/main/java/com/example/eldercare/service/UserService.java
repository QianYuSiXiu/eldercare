package com.example.eldercare.service;

import com.example.eldercare.core.vo.UserVO;
import com.example.eldercare.entity.User;

public interface UserService {
//    User getById(Long id);
    // 根据ID获取脱敏后的用户信息
    UserVO getUserVOById(Long id);
}
