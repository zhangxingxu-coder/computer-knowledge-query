package com.ckq.controller;

import com.ckq.dto.LoginResponse;
import com.ckq.dto.SessionDTO;
import com.ckq.dto.SuccessResponse;
import com.ckq.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AuthController 单元测试（FR-05.1 / FR-05.3 / FR-05.4）
 * 覆盖登录、登出、会话状态查询
 */
@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // 测试场景：登录成功返回 token 与用户信息
    @Test
    void shouldReturnLoginResponse_whenLoginSuccess() throws Exception {
        when(authService.login("user1", "password123"))
                .thenReturn(new LoginResponse("token-123", "U-001", "学习者"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content("{\"username\":\"user1\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-123"))
                .andExpect(jsonPath("$.userId").value("U-001"))
                .andExpect(jsonPath("$.role").value("学习者"));
    }

    // 测试场景：登录凭证错误返回 401
    @Test
    void shouldReturn401_whenLoginFailed() throws Exception {
        when(authService.login("user1", "wrong"))
                .thenThrow(new com.ckq.common.exception.AuthenticationException("账号或密码错误"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content("{\"username\":\"user1\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("401"))
                .andExpect(jsonPath("$.message").value("账号或密码错误"));
    }

    // 测试场景：登出成功返回 success
    @Test
    void shouldReturnSuccess_whenLogout() throws Exception {
        doNothing().when(authService).logout(anyString());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer token-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    // 测试场景：会话状态查询返回空会话（未登录）
    @Test
    void shouldReturnEmptySession_whenNotLoggedIn() throws Exception {
        when(authService.getSession(null)).thenReturn(null);

        mockMvc.perform(get("/api/v1/auth/session"))
                .andExpect(status().isOk());
    }

    // 测试场景：会话状态查询返回当前会话
    @Test
    void shouldReturnSession_whenLoggedIn() throws Exception {
        SessionDTO session = new SessionDTO();
        session.setUserId("U-001");
        session.setRole("学习者");
        session.setStatus("启用");
        when(authService.getSession("token-123")).thenReturn(session);

        mockMvc.perform(get("/api/v1/auth/session")
                        .header("Authorization", "Bearer token-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("U-001"))
                .andExpect(jsonPath("$.role").value("学习者"))
                .andExpect(jsonPath("$.status").value("启用"));
    }
}