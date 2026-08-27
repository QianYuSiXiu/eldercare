package com.example.eldercare.api.controller;

import com.example.eldercare.api.service.ProfileService;
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.dto.UpdatePasswordDTO;
import com.example.eldercare.core.dto.UpdateProfileDTO;
import com.example.eldercare.core.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 会员个人中心接口
 * */

@RestController
@RequestMapping("/api/member/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;
    /** 获取当前用户个人信息 */
    @GetMapping
    public Result<UserVO> getProfile(){
        UserVO userVO = profileService.getCurrentUser();
        return Result.success(userVO);
    }

    /** 修改当前用户个人资料 */
    @PutMapping
    public Result<Void> updateProfile(
            @Valid @RequestBody UpdateProfileDTO dto
    ){
        profileService.updateProfile(dto);
        return Result.success();
    }

    /** 修改当前用户密码 */
    @PutMapping("/password")
    public Result<Void> updatePassword(
            @Valid @RequestBody UpdatePasswordDTO dto
    ){
        profileService.updatePassword(dto);
        return Result.success();
    }
}
