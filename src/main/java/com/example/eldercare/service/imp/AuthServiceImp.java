package com.example.eldercare.service.imp;

import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.dto.RefreshTokenDTO;
import com.example.eldercare.core.dto.UserLoginDTO;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.exception.BusinessException;
import com.example.eldercare.core.util.JwtUtil;
import com.example.eldercare.core.util.PasswordUtil;
import com.example.eldercare.core.vo.TokenVO;
import com.example.eldercare.core.vo.UserVO;
import com.example.eldercare.entity.RefreshToken;
import com.example.eldercare.entity.User;
import com.example.eldercare.mapper.RefreshTokenMapper;
import com.example.eldercare.mapper.UserMapper;
import com.example.eldercare.service.AuthService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.TSFBuilder;
import tools.jackson.databind.util.BeanUtil;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j // 日志
@Service
@RequiredArgsConstructor
public class AuthServiceImp implements AuthService {

    private final UserMapper um;
    private final RefreshTokenMapper rtm;
    private final JwtUtil jw;
    private final RedisTemplate<String,Object> rt;

    @Value("${jwt.access-token-expire}") // Access Token 过期时间
    private Long accessTokenExpire;
    @Value("${jwt.refresh-token-expire}") // Refresh Token 过期时间
    private Long refreshTokenExpire;

    @Override
    //只要这个方法抛出了任何属于 Exception 家族的异常（无论是运行时异常还是受检异常），全部回滚
    //防范数据半写状态：确保“删旧令牌”和“存新令牌”作为一个不可分割的原子单元执行
    @Transactional(rollbackFor = Exception.class)
    public TokenVO login(UserLoginDTO dto) {
        // 1. 查询用户
        User user = um.selectByPhone(dto.getPhone());
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 2. 校验账号状态
        if(!"启用".equals(user.getStatus())){
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        // 3. 对比密码密文
        if(!PasswordUtil.matches(dto.getPassword(), user.getPassword())){
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        // 4. 签发双Token
        String accessToken = jw.generateAccessToken(
                user.getId(), user.getPhone(), user.getRole());
        String refreshTokenStr = jw.generateRefreshToken(user.getId());
        // 5. 持久化Refresh Token（先删后插，保证单点登陆刷新）
        rtm.deleteByUserId(user.getId());
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setToken(refreshTokenStr);
        refreshToken.setExpireTime(LocalDateTime.now().plusSeconds(refreshTokenExpire));
        rtm.insert(refreshToken);
        // 6. 拼装出参
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        log.info("用户登陆成功: userId={}, phone={}, role={}",
                user.getId(), user.getPhone(), user.getRole());
        return TokenVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenStr)
                .expiresIn(accessTokenExpire)
                .userInfo(userVO)
                .build();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenVO refresh(RefreshTokenDTO dto) {
        String tokenStr = dto.getRefreshToken();
        // 1.  基础合法性验签
        if(!jw.validateToken(tokenStr)){
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(),
                    "Refresh Token过期或无效");
        }

        // 2. 验证数据库中是否存在且未过期
        RefreshToken record = rtm.selectByToken(tokenStr);
        if(record == null ||
        record.getExpireTime().isBefore(LocalDateTime.now())){
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(),
                    "登录态已失效，请重新登陆");
        }

        // 3. 获取用户信息
        Long userId = jw.getUserId(tokenStr);
        User user = um.selectById(userId);
        if(user == null || !"启用".equals(user.getStatus())){
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        // 4. 签发全新的AccessToken
        String newAccessToken = jw.generateAccessToken(
                user.getId(), user.getPhone(), user.getRole());
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return TokenVO.builder()
                .accessToken(newAccessToken)
                .refreshToken(tokenStr) // 保持原 Refresh Token 或可轮换
                .expiresIn(accessTokenExpire)
                .userInfo(userVO)
                .build();
    }

    @Override
    public void logout(String authorizationHeader) {
        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")){
            return;
        }
        String accessToken = authorizationHeader.substring(7);

        try{
            // 1. 获取Token前的jti和剩余有效秒数
            String jti = jw.getJti(accessToken);
            Long remainingSeconds = jw.getRemainingExpirationSeconds(accessToken);
            Long userId = jw.getUserId(accessToken);

            // 2. 加入Redis 黑名单
            if(remainingSeconds > 0){
                String blacklistKey = "jwt:blacklist:" + jti;
                rt.opsForValue().set(
                        blacklistKey, "1", remainingSeconds, TimeUnit.SECONDS);
            }

            // 3. 删除数据量中的refresh Token
            rtm.deleteByUserId(userId);

            log.info("用户注销成功，userId = {},jti = {}", userId, jti);
        }catch (Exception e){
            log.warn("注销解析Token异常（可能已自然过期）：{}",e.getMessage());
        }
    }

    @Override
    public UserVO getCurrentUserInfo() {
        Long userId = UserContext.getUserId();
        if(userId == null){
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        User user = um.selectById(userId);
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user,userVO);
        return userVO;
    }
}
