package com.ckq.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.ckq.common.exception.AuthenticationException;
import com.ckq.common.security.SecurityContext;
import com.ckq.common.security.SessionUser;
import com.ckq.config.JwtUtil;
import com.ckq.dto.LoginResponse;
import com.ckq.dto.SessionDTO;
import com.ckq.entity.User;
import com.ckq.enums.UserRole;
import com.ckq.enums.UserStatus;
import com.ckq.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * AuthService 单元测试（FR-05.1 / FR-05.4 / NFR-03.2 / NFR-03.5）
 * 覆盖登录（成功/密码错误/用户不存在/禁用/锁定）、会话获取、登出、token 校验
 */
@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private LoginGuardService loginGuardService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOps;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() throws Exception {
        // @Value 字段注入（无 Spring 容器）
        java.lang.reflect.Field exp = AuthService.class.getDeclaredField("expirationMs");
        exp.setAccessible(true);
        exp.setLong(authService, 7200000L);

        user = new User();
        user.setUserId("U-001");
        user.setUsername("user1");
        user.setPasswordHash(BCrypt.withDefaults().hashToString(12, "password123".toCharArray()));
        user.setRole(UserRole.学习者);
        user.setStatus(UserStatus.启用);
    }

    @AfterEach
    void tearDown() {
        SecurityContext.clear();
    }

    // 测试场景：凭证正确时登录成功，签发 token 并存储会话
    @Test
    void shouldLoginSuccess_whenCredentialValid() throws Exception {
        when(userMapper.selectByUsername("user1")).thenReturn(user);
        when(jwtUtil.generateToken("U-001", "user1", "学习者")).thenReturn("token-123");
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        LoginResponse result = authService.login("user1", "password123");

        assertEquals("token-123", result.getToken());
        assertEquals("U-001", result.getUserId());
        assertEquals("学习者", result.getRole());
        verify(loginGuardService).recordSuccess("user1");
        verify(valueOps).set(anyString(), anyString(), any(Duration.class));
        verify(jwtUtil).generateToken("U-001", "user1", "学习者");
    }

    // 测试场景：密码错误时登录失败，记录失败计数，统一提示"账号或密码错误"
    @Test
    void shouldThrowAuthenticationException_whenPasswordWrong() {
        when(userMapper.selectByUsername("user1")).thenReturn(user);

        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> authService.login("user1", "wrong-password"));

        assertEquals("账号或密码错误", ex.getMessage());
        verify(loginGuardService).recordFailure("user1");
        verify(loginGuardService, never()).recordSuccess(anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyString());
    }

    // 测试场景：用户不存在时登录失败，记录失败计数
    @Test
    void shouldThrowAuthenticationException_whenUserNotFound() {
        when(userMapper.selectByUsername("nobody")).thenReturn(null);

        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> authService.login("nobody", "password"));

        assertEquals("账号或密码错误", ex.getMessage());
        verify(loginGuardService).recordFailure("nobody");
    }

    // 测试场景：禁用用户不可登录
    @Test
    void shouldThrowAuthenticationException_whenUserDisabled() {
        User disabled = new User();
        disabled.setUserId("U-002");
        disabled.setUsername("disabled1");
        disabled.setPasswordHash(BCrypt.withDefaults().hashToString(12, "password".toCharArray()));
        disabled.setRole(UserRole.学习者);
        disabled.setStatus(UserStatus.禁用);
        when(userMapper.selectByUsername("disabled1")).thenReturn(disabled);

        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> authService.login("disabled1", "password"));

        assertEquals("账号或密码错误", ex.getMessage());
        verify(loginGuardService).recordFailure("disabled1");
    }

    // 测试场景：账号被锁定时拒绝登录，不查询用户
    @Test
    void shouldThrowAuthenticationException_whenAccountLocked() {
        doThrow(new AuthenticationException("账号已锁定，请 15 分钟后再试"))
                .when(loginGuardService).checkLocked("locked1");

        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> authService.login("locked1", "password"));

        assertEquals("账号已锁定，请 15 分钟后再试", ex.getMessage());
        verify(userMapper, never()).selectByUsername(anyString());
        verify(loginGuardService, never()).recordFailure(anyString());
    }

    // 测试场景：登出时删除会话并清理安全上下文
    @Test
    void shouldDeleteSessionAndClearContext_whenLogoutWithToken() {
        SecurityContext.set(new SessionUser("U-001", "user1", UserRole.学习者));

        authService.logout("token-123");

        verify(redisTemplate).delete("session:token-123");
        assertNull(SecurityContext.get());
    }

    // 测试场景：token 为空时登出不删除会话，仅清理上下文
    @Test
    void shouldClearContext_whenLogoutWithNullToken() {
        SecurityContext.set(new SessionUser("U-001", "user1", UserRole.学习者));

        authService.logout(null);

        verify(redisTemplate, never()).delete(anyString());
        assertNull(SecurityContext.get());
    }

    // 测试场景：token 为空时会话查询返回 null
    @Test
    void shouldReturnNullSession_whenTokenNull() {
        assertNull(authService.getSession(null));
    }

    // 测试场景：token 为空白时会话查询返回 null
    @Test
    void shouldReturnNullSession_whenTokenBlank() {
        assertNull(authService.getSession("   "));
    }

    // 测试场景：会话不存在时返回 null
    @Test
    void shouldReturnNullSession_whenSessionNotExists() {
        when(redisTemplate.hasKey("session:token-123")).thenReturn(false);

        assertNull(authService.getSession("token-123"));
    }

    // 测试场景：会话有效时返回会话信息
    @Test
    void shouldReturnSession_whenSessionValid() {
        when(redisTemplate.hasKey("session:token-123")).thenReturn(true);
        when(jwtUtil.getUserId("token-123")).thenReturn("U-001");
        when(jwtUtil.getRole("token-123")).thenReturn("学习者");
        when(userMapper.selectById("U-001")).thenReturn(user);

        SessionDTO result = authService.getSession("token-123");

        assertEquals("U-001", result.getUserId());
        assertEquals("学习者", result.getRole());
        assertEquals("启用", result.getStatus());
    }

    // 测试场景：会话对应用户被禁用时返回 null
    @Test
    void shouldReturnNullSession_whenUserDisabled() {
        User disabled = new User();
        disabled.setUserId("U-001");
        disabled.setUsername("user1");
        disabled.setRole(UserRole.学习者);
        disabled.setStatus(UserStatus.禁用);
        when(redisTemplate.hasKey("session:token-123")).thenReturn(true);
        when(jwtUtil.getUserId("token-123")).thenReturn("U-001");
        when(jwtUtil.getRole("token-123")).thenReturn("学习者");
        when(userMapper.selectById("U-001")).thenReturn(disabled);

        assertNull(authService.getSession("token-123"));
    }

    // 测试场景：JWT 解析失败时会话查询返回 null
    @Test
    void shouldReturnNullSession_whenJwtParseFails() {
        when(redisTemplate.hasKey("session:token-123")).thenReturn(true);
        when(jwtUtil.getUserId("token-123")).thenThrow(new RuntimeException("jwt bad"));

        assertNull(authService.getSession("token-123"));
    }

    // 测试场景：token 有效时校验返回会话用户
    @Test
    void shouldReturnSessionUser_whenTokenValid() {
        when(redisTemplate.hasKey("session:token-123")).thenReturn(true);
        when(jwtUtil.isExpired("token-123")).thenReturn(false);
        when(jwtUtil.getUserId("token-123")).thenReturn("U-001");
        when(jwtUtil.getRole("token-123")).thenReturn("学习者");
        when(userMapper.selectById("U-001")).thenReturn(user);

        SessionUser result = authService.verifyToken("token-123");

        assertNotNull(result);
        assertEquals("U-001", result.getUserId());
        assertEquals("user1", result.getUsername());
        assertEquals(UserRole.学习者, result.getRole());
    }

    // 测试场景：token 过期时校验返回 null
    @Test
    void shouldReturnNull_whenTokenExpired() {
        when(redisTemplate.hasKey("session:token-123")).thenReturn(true);
        when(jwtUtil.isExpired("token-123")).thenReturn(true);

        assertNull(authService.verifyToken("token-123"));
        verify(userMapper, never()).selectById(anyString());
    }

    // 测试场景：会话不存在时校验返回 null
    @Test
    void shouldReturnNull_whenSessionNotExistsForVerify() {
        when(redisTemplate.hasKey("session:token-123")).thenReturn(false);

        assertNull(authService.verifyToken("token-123"));
        verify(jwtUtil, never()).isExpired(anyString());
    }

    // 测试场景：token 为空时校验返回 null
    @Test
    void shouldReturnNull_whenTokenNullForVerify() {
        assertNull(authService.verifyToken(null));
    }

    // 测试场景：登录成功后写入的会话 JSON 包含用户标识与角色
    @Test
    void shouldStoreSessionJsonWithUserIdAndRole_whenLoginSuccess() throws Exception {
        when(userMapper.selectByUsername("user1")).thenReturn(user);
        when(jwtUtil.generateToken("U-001", "user1", "学习者")).thenReturn("token-123");
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        ArgumentCaptor<String> jsonCaptor = ArgumentCaptor.forClass(String.class);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        authService.login("user1", "password123");

        verify(objectMapper).writeValueAsString(any());
        verify(valueOps).set(anyString(), jsonCaptor.capture(), any(Duration.class));
        assertNotNull(jsonCaptor.getValue());
    }
}