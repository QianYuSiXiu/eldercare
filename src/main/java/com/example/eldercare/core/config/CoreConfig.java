package com.example.eldercare.core.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域资源共享（CORS）全局配置
 * */

@Configuration
public class CoreConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 匹配所有接口路径
                .allowedOriginPatterns("*") // 允许所有来源（生产环境可限制为具体域名）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH") // 允许的 HTTP 方法
                .allowedHeaders("*") // 允许携带任何请求头（如 Authorization、Content-Type）
                .allowCredentials(true) // 允许携带 Cookie / 认证凭据
                .maxAge(3600); // 预检请求 (OPTIONS) 缓存 1 小时，减少探测请求频次
    }

}
