package com.ckq.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 工具：签发、解析、校验
 * 设计：JWT + Session（JWT 无状态签发，Redis 存储会话状态支持强制失效）
 */
@Component
public class JwtUtil {

    /**
     * JWT 签名密钥：强制由外部环境变量 JWT_SECRET 提供，源码不硬编码默认值。
     * 生产环境必须设置 ≥256 位随机密钥，否则启动时 HMAC 密钥构造将失败。
     */
    @Value("${jwt.secret:}")
    private String secret;

    @Value("${jwt.expiration-ms:7200000}")
    private long expirationMs;

    @Value("${jwt.refresh-ms:604800000}")
    private long refreshMs;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 签发 JWT
     */
    public String generateToken(String userId, String username, String role) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(expirationMs);
        return Jwts.builder()
                .subject(userId)
                .claim("username", username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key())
                .compact();
    }

    /**
     * 解析 JWT 返回 Claims
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从 token 获取用户标识
     */
    public String getUserId(String token) {
        return parseToken(token).getSubject();
    }

    /**
     * 从 token 获取角色
     */
    public String getRole(String token) {
        return parseToken(token).get("role", String.class);
    }

    /**
     * 校验 token 是否过期
     */
    public boolean isExpired(String token) {
        return parseToken(token).getExpiration().before(new Date());
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public long getRefreshMs() {
        return refreshMs;
    }
}