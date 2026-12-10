package com.ckq.common.security;

import com.ckq.enums.UserRole;

import lombok.Data;

/**
 * 当前登录用户信息（线程级）
 */
@Data
public class SessionUser {

    private String userId;
    private String username;
    private UserRole role;

    public SessionUser() {
    }

    public SessionUser(String userId, String username, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }
}