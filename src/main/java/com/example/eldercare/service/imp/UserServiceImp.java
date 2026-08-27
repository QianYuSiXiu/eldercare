package com.example.eldercare.service.imp;

import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.vo.UserVO;
import com.example.eldercare.entity.User;
import com.example.eldercare.mapper.UserMapper;
import com.example.eldercare.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import tools.jackson.databind.util.BeanUtil;

@Service
// 这个注解Lombok会自动生成构造方法。效果相当于：
// public UserServiceImpl(UserMapper userMapper) {this.userMapper = userMapper;}
// 相比@Autowired，这个注解的优势：
/*
* 1. 依赖明确，类需要什么依赖可以直接从构造器看到
* 2. 可以用final，对象创建后依赖不会被重新赋值
* 3. 更方便测试，测试时可以直接new UserServiceImpl(mockMapper);
* */

@RequiredArgsConstructor
public class UserServiceImp implements UserService {
    private final UserMapper um;

    @Override
    public UserVO getUserVOById(Long id) {
        // 1. 查询数据库
        User user = um.selectById(id);
        // 2. 若不存在，主动抛出异常，由全局异常处理器捕获
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 3. 实体属性拷贝到VO(剔除password等敏感信息)
        UserVO uv = new UserVO();
        BeanUtils.copyProperties(user, uv);

        return uv;
    }

//    @Override
//    public User getById(Long id) {
//        return um.selectById(id);
//    }
}
