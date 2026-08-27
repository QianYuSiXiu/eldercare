package com.example.eldercare.core.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JJWT 0.13.0 规范的令牌生成、解析与校验工具类
 */
@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-expire}")
    private Long accessTokenExpire;

    @Value("${jwt.refresh-token-expire}")
    private Long refreshTokenExpire;

    private SecretKey key;

    @PostConstruct
    public void init() {
        // 根据 secret 字符串生成符合 HMAC-SHA256 安全规范的 SecretKey
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 1. 签发 Access Token（有效期按配置文件设定，例如 24 小时）
     * @param userId   用户 ID
     * @param phone    手机号
     * @param role     角色编码（MEMBER / ADMIN）
     * @return JWT 字符串
     */
    public String generateAccessToken(Long userId, String phone, String role) {
        return generateToken(userId, phone, role, accessTokenExpire, "ACCESS");
    }

    /**
     * 2. 签发 Refresh Token（长期，7 天）
     * @param userId 用户 ID
     * @return JWT 字符串
     */
    public String generateRefreshToken(Long userId) {
        return generateToken(userId, null, null, refreshTokenExpire, "REFRESH");
    }

    /**
     * 基础 Token 签发引擎
     */
    private String generateToken(Long userId, String phone, String role, Long expireSeconds, String tokenType) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expireSeconds * 1000L);
        // 生成唯一 JWT ID，用于后续 Redis 黑名单拉黑
        String jti = UUID.randomUUID().toString().replace("-", "");

        return Jwts.builder()
                .id(jti)                                // jti: 唯一标识
                .subject(String.valueOf(userId))        // sub: 用户 ID
                .claim("phone", phone)                  // 自定义声明：手机号
                .claim("role", role)                    // 自定义声明：角色
                .claim("token_type", tokenType)         // 标识 token 类型
                .issuedAt(now)                          // iat: 签发时间
                .expiration(expiration)                 // exp: 过期时间
                .signWith(key)                          // 使用 HMAC-SHA256 密钥签名
                .compact();
    }

    /**
     * 3. 解析与验签 JWT 令牌并提取 Claims 载荷
     * @param token JWT 字符串
     * @return Claims 载荷
     * @throws ExpiredJwtException 令牌已过期
     * @throws JwtException        令牌篡改或无效
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)                        // 指定验签密钥
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 4. 提取用户 ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 5. 提取用户角色
     */
    public String getRole(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", String.class);
    }

    /**
     * 6. 提取 JWT 唯一标识 (jti)
     */
    public String getJti(String token) {
        Claims claims = parseToken(token);
        return claims.getId();
    }

    /**
     * 7. 计算 Token 剩余有效秒数（用于设置 Redis 黑名单过期时间）
     */
    public Long getRemainingExpirationSeconds(String token) {
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            long diff = expiration.getTime() - System.currentTimeMillis();
            return diff > 0 ? diff / 1000 : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * 8. 快速校验 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT 令牌校验无效: {}", e.getMessage());
            return false;
        }
    }
}