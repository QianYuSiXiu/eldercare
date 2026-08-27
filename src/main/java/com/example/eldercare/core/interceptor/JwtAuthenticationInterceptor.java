package com.example.eldercare.core.interceptor;

/**
 * JWT 认证与黑名单检查拦截器
 * */
import com.example.eldercare.core.common.Result;
import com.example.eldercare.core.context.UserContext;
import com.example.eldercare.core.enums.ResultCode;
import com.example.eldercare.core.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Slf4j
@Component // 标记这是一个Spring组件
@RequiredArgsConstructor // 生成构造函数，包含所有final字段
public class JwtAuthenticationInterceptor implements HandlerInterceptor {
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String,Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception{
        // 1. 放行OPTIONS 预检请求（支持CORS）
        if("OPTIONS".equalsIgnoreCase(request.getMethod())){
            return true;
        }

        // 2. 提取Authorization Header
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return returnUnauthorizedJson(response, "缺少访问令牌，请先登录");
        }
        String token = authHeader.substring(7);

        // 3. 校验Token密码学签名与有效期
        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        }catch (Exception e){
            log.warn("Token验签失败：{}", e.getMessage());
            return returnUnauthorizedJson(response, "登陆令牌无效或已过期");
        }

        // 4. 检验Token是否在Redi吊销黑名单中
        String jti = claims.getId();
        String blacklistKey = "jwt:blacklist:" + jti;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(blacklistKey))){
            log.warn("拦截到已注销的黑名单Token：jti={}",jti);
            return returnUnauthorizedJson(response,"该账号已在其他终端登出，请重新登录");
        }

        // 5. 绑定刀ThreadLocal用户上下文
        Long userId = Long.parseLong(claims.getSubject());
        String phone = claims.get("phone",String.class);
        String role = claims.get("role",String.class);

        UserContext.set(new UserContext.CurrentUserInfo(userId, phone, role));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束，务必清理 ThreadLocal，防止线程池复用引发内存泄漏
        UserContext.clear();
    }

    private boolean returnUnauthorizedJson(HttpServletResponse response, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // HTTP 401
        Result<Void> errorResult = Result.error(ResultCode.UNAUTHORIZED.getCode(), message);
        response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        return false;
    }
}


























