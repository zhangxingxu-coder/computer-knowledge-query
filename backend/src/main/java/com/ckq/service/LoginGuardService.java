package com.ckq.service;

import com.ckq.common.exception.AuthenticationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * 登录防暴力服务：登录失败计数与账号锁定
 * 连续 5 次失败锁定 15 分钟（NFR-03.5）
 */
@Service
public class LoginGuardService {

    @Value("${ckq.login.max-failures:5}")
    private int maxFailures;

    @Value("${ckq.login.lock-minutes:15}")
    private int lockMinutes;

    @org.springframework.beans.factory.annotation.Autowired
    private StringRedisTemplate redisTemplate;

    private static final String FAIL_KEY_PREFIX = "login:failures:";
    private static final String LOCK_KEY_PREFIX = "login:lock:";

    /**
     * 校验账号是否被锁定，锁定则抛出异常
     */
    public void checkLocked(String username) {
        String lockKey = LOCK_KEY_PREFIX + username;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
            throw new AuthenticationException("账号已锁定，请 " + lockMinutes + " 分钟后再试");
        }
    }

    /**
     * 记录登录失败，达到阈值则锁定
     */
    public void recordFailure(String username) {
        String failKey = FAIL_KEY_PREFIX + username;
        Long count = redisTemplate.opsForValue().increment(failKey);
        if (count == null) {
            count = 1L;
        }
        if (count >= maxFailures) {
            String lockKey = LOCK_KEY_PREFIX + username;
            redisTemplate.opsForValue().set(lockKey, "1", Duration.ofMinutes(lockMinutes));
            redisTemplate.delete(failKey);
            throw new AuthenticationException("账号已锁定，请 " + lockMinutes + " 分钟后再试");
        }
    }

    /**
     * 记录登录成功，清除失败计数
     */
    public void recordSuccess(String username) {
        redisTemplate.delete(FAIL_KEY_PREFIX + username);
    }
}