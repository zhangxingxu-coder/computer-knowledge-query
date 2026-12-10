package com.ckq.common.security;

/**
 * 当前请求会话用户持有器（线程级，请求结束后清理）
 */
public final class SecurityContext {

    private static final ThreadLocal<SessionUser> HOLDER = new ThreadLocal<>();

    private SecurityContext() {
    }

    public static void set(SessionUser user) {
        HOLDER.set(user);
    }

    public static SessionUser get() {
        return HOLDER.get();
    }

    public static String getCurrentUserId() {
        SessionUser user = HOLDER.get();
        return user != null ? user.getUserId() : null;
    }

    public static String getCurrentUsername() {
        SessionUser user = HOLDER.get();
        return user != null ? user.getUsername() : null;
    }

    public static void clear() {
        HOLDER.remove();
    }
}