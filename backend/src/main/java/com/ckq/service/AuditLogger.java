package com.ckq.service;

import com.ckq.common.security.SecurityContext;
import com.ckq.common.security.SessionUser;
import com.ckq.entity.AuditLog;
import com.ckq.mapper.AuditLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 审计日志记录器：上下架与删除操作审计（操作人、时间、内容、IP）
 * 只追加不可删改（NFR-03.4）
 */
@Component
public class AuditLogger {

    @Autowired
    private AuditLogMapper auditLogMapper;

    /**
     * 记录审计日志
     */
    public void log(String operationType, String operationContent) {
        SessionUser user = SecurityContext.get();
        AuditLog log = new AuditLog();
        log.setLogId(java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase());
        log.setOperationType(operationType);
        log.setOperationContent(operationContent);
        log.setOperatorId(user != null ? user.getUserId() : "system");
        log.setOperatorName(user != null ? user.getUsername() : "system");
        log.setIpAddress(resolveClientIp());
        log.setOperatedAt(LocalDateTime.now());
        auditLogMapper.insert(log);
    }

    private String resolveClientIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                return null;
            }
            jakarta.servlet.http.HttpServletRequest request = attrs.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            return ip;
        } catch (Exception e) {
            return null;
        }
    }
}