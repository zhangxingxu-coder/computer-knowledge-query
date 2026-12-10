package com.ckq.service;

import com.ckq.common.exception.AuthenticationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * LoginGuardService 单元测试（NFR-03.5）
 * 覆盖登录失败计数、账号锁定（5 次失败锁定 15 分钟）、解锁
 */
@ExtendWith(MockitoExtension.class)
public class LoginGuardServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOps;

    @InjectMocks
    private LoginGuardService loginGuardService;

    @BeforeEach
    void setUp() throws Exception {
        // @Value 字段注入（无 Spring 容器）
        java.lang.reflect.Field max = LoginGuardService.class.getDeclaredField("maxFailures");
        max.setAccessible(true);
        max.setInt(loginGuardService, 5);
        java.lang.reflect.Field lock = LoginGuardService.class.getDeclaredField("lockMinutes");
        lock.setAccessible(true);
        lock.setInt(loginGuardService, 15);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
    }

    // 测试场景：账号未锁定时校验通过
    @Test
    void shouldNotThrow_whenAccountNotLocked() {
        when(redisTemplate.hasKey(anyString())).thenReturn(false);

        loginGuardService.checkLocked("user1");

        verify(redisTemplate).hasKey(anyString());
    }

    // 测试场景：账号锁定时校验抛出 401
    @Test
    void shouldThrowAuthenticationException_whenAccountLocked() {
        when(redisTemplate.hasKey(anyString())).thenReturn(true);

        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> loginGuardService.checkLocked("user1"));

        assertEquals("账号已锁定，请 15 分钟后再试", ex.getMessage());
    }

    // 测试场景：登录失败未达阈值时仅递增计数，不锁定
    @Test
    void shouldIncrementFailureCount_whenBelowThreshold() {
        when(valueOps.increment(anyString())).thenReturn(1L);

        loginGuardService.recordFailure("user1");

        verify(valueOps).increment(anyString());
        verify(valueOps, never()).set(anyString(), anyString(), any(Duration.class));
        verify(valueOps, never()).delete(anyString());
    }

    // 测试场景：连续 5 次失败后锁定账号并清除失败计数
    @Test
    void shouldLockAccount_whenFailuresReachThreshold() {
        when(valueOps.increment(anyString())).thenReturn(1L, 2L, 3L, 4L, 5L);

        for (int i = 0; i < 4; i++) {
            loginGuardService.recordFailure("user1");
        }
        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> loginGuardService.recordFailure("user1"));

        assertEquals("账号已锁定，请 15 分钟后再试", ex.getMessage());
        verify(valueOps).set(anyString(), anyString(), any(Duration.class));
        verify(valueOps).delete(anyString());
    }

    // 测试场景：登录成功清除失败计数
    @Test
    void shouldClearFailureCount_whenRecordSuccess() {
        loginGuardService.recordSuccess("user1");

        verify(valueOps).delete(anyString());
    }
}