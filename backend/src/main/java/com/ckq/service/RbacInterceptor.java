package com.ckq.service;

import com.ckq.common.exception.AuthenticationException;
import com.ckq.common.exception.AuthorizationException;
import com.ckq.common.security.SecurityContext;
import com.ckq.common.security.SessionUser;
import com.ckq.enums.UserRole;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * RBAC 权限校验拦截器：基于角色控制功能访问
 * 管理接口 /admin 前缀独立校验，越权返回 403
 * FR-05.2 / NFR-03.3
 */
@Component
public class RbacInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();

        // 管理接口前缀校验
        if (path.contains("/admin/")) {
            SessionUser user = SecurityContext.get();
            if (user == null) {
                throw new AuthenticationException("请先登录");
            }
            // 用户管理与审计日志查询：仅系统管理员
            if (path.contains("/admin/users") || path.contains("/admin/audit-logs")) {
                if (user.getRole() != UserRole.系统管理员) {
                    throw new AuthorizationException("无权限访问");
                }
            } else {
                // 内容管理：内容管理员或系统管理员
                if (user.getRole() != UserRole.内容管理员 && user.getRole() != UserRole.系统管理员) {
                    throw new AuthorizationException("无权限访问");
                }
            }
        }
        return true;
    }
}