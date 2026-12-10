package com.ckq.config;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JwtUtil 单元测试（JWT 签发/解析/过期校验）
 * @Value 字段通过反射注入（无 Spring 容器）
 */
public class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET = "ckq-jwt-secret-key-2026-0123456789-abcdefghijklmnopqrstuvwxyz";

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = new JwtUtil();
        setField("secret", SECRET);
        setField("expirationMs", 7200000L);
        setField("refreshMs", 604800000L);
    }

    // 测试场景：生成 token 后可解析出正确的用户标识与角色
    @Test
    void shouldGenerateAndParseToken_withCorrectClaims() throws Exception {
        String token = jwtUtil.generateToken("U-001", "user1", "学习者");

        assertNotNull(token);
        assertEquals("U-001", jwtUtil.getUserId(token));
        assertEquals("学习者", jwtUtil.getRole(token));

        Claims claims = jwtUtil.parseToken(token);
        assertEquals("U-001", claims.getSubject());
        assertEquals("user1", claims.get("username", String.class));
    }

    // 测试场景：未过期 token 校验返回 false
    @Test
    void shouldReturnFalse_whenTokenNotExpired() throws Exception {
        setField("expirationMs", 7200000L);
        String token = jwtUtil.generateToken("U-001", "user1", "学习者");

        assertFalse(jwtUtil.isExpired(token));
    }

    // 测试场景：已过期 token 校验返回 true
    @Test
    void shouldReturnTrue_whenTokenExpired() throws Exception {
        setField("expirationMs", -1000L);
        String token = jwtUtil.generateToken("U-001", "user1", "学习者");

        assertTrue(jwtUtil.isExpired(token));
    }

    // 测试场景：解析非法 token 抛出异常
    @Test
    void shouldThrow_whenParseInvalidToken() {
        assertThrows(Exception.class, () -> jwtUtil.parseToken("invalid.token.here"));
    }

    // 测试场景：getExpirationMs 与 getRefreshMs 返回配置值
    @Test
    void shouldReturnConfiguredValues_whenGetExpirationAndRefresh() {
        assertEquals(7200000L, jwtUtil.getExpirationMs());
        assertEquals(604800000L, jwtUtil.getRefreshMs());
    }

    private void setField(String name, Object value) throws Exception {
        java.lang.reflect.Field field = JwtUtil.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(jwtUtil, value);
    }
}