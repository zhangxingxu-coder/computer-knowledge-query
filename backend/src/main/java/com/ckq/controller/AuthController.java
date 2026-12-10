package com.ckq.controller;

import com.ckq.common.exception.AuthenticationException;

import com.ckq.dto.LoginRequest;
import com.ckq.dto.LoginResponse;
import com.ckq.dto.SessionDTO;
import com.ckq.dto.SuccessResponse;
import com.ckq.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户与权限 Controller
 * FR-05.1 / FR-05.3 / FR-05.4
 */
@RestController
@RequestMapping("/api/v1")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * POST /api/v1/auth/login — 用户登录
     */
    @PostMapping("/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.getUsername(), request.getPassword());
    }

    /**
     * POST /api/v1/auth/logout — 用户退出（需登录）
     */
    @PostMapping("/auth/logout")
    public SuccessResponse logout(HttpServletRequest request) {
        String token = extractToken(request);
        authService.logout(token);
        return new SuccessResponse(true);
    }

    /**
     * GET /api/v1/auth/session — 会话状态
     */
    @GetMapping("/auth/session")
    public SessionDTO session(HttpServletRequest request) {
        String token = extractToken(request);
        SessionDTO session = authService.getSession(token);
        if (session == null) {
            return new SessionDTO();
        }
        return session;
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}