package com.ckq.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.ckq.common.exception.AuthenticationException;
import com.ckq.common.security.SecurityContext;
import com.ckq.common.security.SessionUser;
import com.ckq.common.util.IdUtil;
import com.ckq.config.JwtUtil;
import com.ckq.dto.LoginResponse;
import com.ckq.dto.SessionDTO;
import com.ckq.entity.User;
import com.ckq.enums.UserRole;
import com.ckq.enums.UserStatus;
import com.ckq.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * 认证服务：凭证校验、会话签发（JWT + Redis 会话记录）、会话失效
 * FR-05.1 / FR-05.4 / NFR-03.2 / NFR-03.5
 */
@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LoginGuardService loginGuardService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${jwt.expiration-ms:7200000}")
    private long expirationMs;

    private static final String SESSION_PREFIX = "session:";

    /**
     * 用户登录：校验凭证，签发会话
     * 错误统一返回"账号或密码错误"，不区分账号/密码错误
     */
    public LoginResponse login(String username, String password) {
        // 防暴力锁定校验
        loginGuardService.checkLocked(username);
        User user = userMapper.selectByUsername(username);
        boolean credentialValid = false;
        if (user != null && user.getStatus() == UserStatus.启用) {
            credentialValid = BCrypt.verifyer().verify(password.toCharArray(), user.getPasswordHash()).verified;
        }
        if (!credentialValid) {
            // 仅对已存在的用户记录失败计数，避免对任意用户名锁定导致账号锁定 DoS（CWE-799）
            if (user != null) {
                loginGuardService.recordFailure(username);
            }
            // recordFailure 在达到锁定时会抛出异常，此处兜底
            throw new AuthenticationException("账号或密码错误");
        }
        loginGuardService.recordSuccess(username);
        // 签发 JWT
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole().getValue());
        // 存储会话状态（支持强制失效）
        storeSession(token, user);
        return new LoginResponse(token, user.getUserId(), user.getRole().getValue());
    }

    /**
     * 用户退出：销毁会话
     */
    public void logout(String token) {
        if (token != null) {
            redisTemplate.delete(SESSION_PREFIX + token);
        }
        SecurityContext.clear();
    }

    /**
     * 校验会话有效性并返回会话信息
     */
    public SessionDTO getSession(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        // 校验会话是否存在（支持强制失效）
        String sessionKey = SESSION_PREFIX + token;
        if (Boolean.FALSE.equals(redisTemplate.hasKey(sessionKey))) {
            return null;
        }
        try {
            String userId = jwtUtil.getUserId(token);
            String role = jwtUtil.getRole(token);
            User user = userMapper.selectById(userId);
            if (user == null || user.getStatus() != UserStatus.启用) {
                return null;
            }
            SessionDTO dto = new SessionDTO();
            dto.setUserId(user.getUserId());
            dto.setRole(user.getRole().getValue());
            dto.setStatus(user.getStatus().getValue());
            return dto;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 校验 token 有效性并返回会话用户（供拦截器使用）
     */
    public SessionUser verifyToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String sessionKey = SESSION_PREFIX + token;
        if (Boolean.FALSE.equals(redisTemplate.hasKey(sessionKey))) {
            return null;
        }
        try {
            if (jwtUtil.isExpired(token)) {
                return null;
            }
            String userId = jwtUtil.getUserId(token);
            String role = jwtUtil.getRole(token);
            User user = userMapper.selectById(userId);
            if (user == null || user.getStatus() != UserStatus.启用) {
                return null;
            }
            return new SessionUser(user.getUserId(), user.getUsername(), UserRole.valueOf(role));
        } catch (Exception e) {
            return null;
        }
    }

    private void storeSession(String token, User user) {
        try {
            SessionUser sessionUser = new SessionUser(user.getUserId(), user.getUsername(), user.getRole());
            String json = objectMapper.writeValueAsString(sessionUser);
            redisTemplate.opsForValue().set(SESSION_PREFIX + token, json, Duration.ofMillis(expirationMs));
        } catch (Exception e) {
            // 会话存储失败不影响登录
        }
    }
}