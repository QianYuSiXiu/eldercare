package com.example.eldercare.api.service;

import com.example.eldercare.core.dto.UpdatePasswordDTO;
import com.example.eldercare.core.dto.UpdateProfileDTO;
import com.example.eldercare.core.vo.UserVO;
import com.example.eldercare.entity.PointTransaction;

import java.util.List;

public interface ProfileService {
    /** 获取当前登陆用户个人信息 */
    UserVO getCurrentUser();
    /** 修改当前登陆用户个人信息 */
    void updateProfile(UpdateProfileDTO dto);
    /** 修改当前登陆用户密码 */
    void updatePassword(UpdatePasswordDTO dto);
    /** 获取当前登陆用户积分流水明细列表  */
    List<PointTransaction> listTransactions(Long userId);

}
