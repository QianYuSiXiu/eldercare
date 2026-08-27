package com.example.eldercare.core.config;

import com.example.eldercare.core.interceptor.JwtAuthenticationInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 路由拦截器配置
 * */

@Configuration  // 标记这是一个配置类
@RequiredArgsConstructor  // 生成构造函数
public class WebMvcConfig implements WebMvcConfigurer {
    private final JwtAuthenticationInterceptor jwtAuthenticationInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthenticationInterceptor)
                .addPathPatterns("/api/**") // 拦截所有 /api/** 业务接口
                .excludePathPatterns(
                        "/api/auth/login",     // 登录接口放行
                        "/api/auth/refresh",   // 刷新 Token 接口放行（内部自检）
                        "/api/sms/send",       // 发送短信验证码放行
                        "/test/**",            // 测试接口放行
                        "/error"               // Spring 默认错误路由放行
                );
    }
}
