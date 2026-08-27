package com.example.eldercare.api.service.impl;

import com.example.eldercare.api.service.ProfileService;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.dto.UpdatePasswordDTO;
import com.example.eldercare.core.dto.UpdateProfileDTO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.util.PasswordUtil;
import com.example.eldercare.core.vo.UserVO;
import com.example.eldercare.entity.PointTransaction;
import com.example.eldercare.entity.User;
import com.example.eldercare.mapper.PointTransactionMapper;
import com.example.eldercare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserMapper userMapper;
    private final PointTransactionMapper pointTransactionMapper;

    @Override
    public UserVO getCurrentUser() {
        Long userId = UserContext.getUserId();
        User user = userMapper.selectById(userId);

        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // Entity -->  VO
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user,userVO);

        return userVO;
    }

    @Override
    public void updateProfile(UpdateProfileDTO dto) {
        Long userId = UserContext.getUserId();
        if(userId == null){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        User user = new User();

        user.setId(userId);
        user.setRealName(dto.getRealName());
        user.setGender(dto.getGender());
        // LocalDate -> LocalDate
        user.setBirthDate(dto.getBirthDate());
        // BigDecimal -> BigDecimal
        user.setHeight(dto.getHeight());
        user.setAvatar(dto.getAvatar());
        user.setEmergencyContact(dto.getEmergencyContact());

        int rows = userMapper.updateProfile(user);

        if (rows != 1) {
            throw new BusinessException(
                    ResultCode.USER_NOT_EXIST,
                    "用户不存在或资料更新失败"
            );
        }
    }

    @Override
    public void updatePassword(UpdatePasswordDTO dto) {
        Long userId = UserContext.getUserId();
        if(userId == null){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 查询当前用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 验证旧密码
        if(!PasswordUtil.matches(
                dto.getOldPassword(),
                user.getPassword()
        )){
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        // BCrypt 加密新密码
        String encodePassword = PasswordUtil.encode(dto.getNewPassword());
        int rows = userMapper.updatePassword(userId, encodePassword);
        if(rows != 1){
            throw new BusinessException(ResultCode.BAD_REQUEST, "密码更新失败");
        }

    }

    @Override
    public List<PointTransaction> listTransactions(Long userId) {
        return pointTransactionMapper.selectByUserId(userId);
    }
}
