package com.example.eldercare.controller;

import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.dto.UserRegisterDTO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.vo.UserVO;
import com.example.eldercare.entity.User;
import com.example.eldercare.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor // 自动生成构造方法
public class TestController {

    private final UserService us;

    /**
     * 测试1 正常查询用户
     *      验证Result统一封装与UserVO脱敏
     * GET http://127.0.0.1:8080/test/user/1
     * */
    @GetMapping("/user/{id}")
    public Result<UserVO> getUser(@PathVariable("id") Long ID){
        UserVO uv = us.getUserVOById(ID);
        return Result.success(uv);
    }

    /**
     * 测试2 ： 触发自定义业务异常
     * GET http://127.0.0.1:8080/test/biz-error
     * */
    @GetMapping("/biz-error")
    public Result<Void> testBizError(){
        throw new BusinessException(ResultCode.POINTS_NOT_ENOUGH);
    }

    /**
     * 测试3 ： 触发参数校验异常
     * POST http://127.0.0.1:8080/test/valid
     * */
    @PostMapping("/valid")
    public Result<String> testValidation(@Valid @RequestBody
                                       UserRegisterDTO dto){
        return Result.success("参数校验通过，手机号为：" + dto.getPhone());
    }

    /**
     * 测试4 ： 触发系统未知异常
     * GET http://127.0.0.1:8080/test/system-error
     * */
    public Result<Void> testSysemError(){
        int i = 1/0;
        return Result.success();
    }


}
