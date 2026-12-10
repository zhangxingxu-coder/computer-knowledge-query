package com.ckq.common;

/**
 * 全局常量
 */
public final class AppConstants {

    private AppConstants() {
    }

    /** API 版本化前缀（NFR-04.3） */
    public static final String API_PREFIX = "/api/v1";

    /** 管理接口前缀（NFR-03.3） */
    public static final String ADMIN_PREFIX = "/admin";

    /** 内容类型：知识点 */
    public static final String TYPE_KNOWLEDGE_POINT = "knowledge_point";

    /** 内容类型：课程 */
    public static final String TYPE_COURSE = "course";

    /** 内容类型：著作章节 */
    public static final String TYPE_BOOK_CHAPTER = "book_chapter";

    /** ES 索引同步消息状态 */
    public static final String SYNC_STATUS_PENDING = "PENDING";
    public static final String SYNC_STATUS_SUCCESS = "SUCCESS";
    public static final String SYNC_STATUS_FAILED = "FAILED";

    /** ES 索引同步操作类型 */
    public static final String SYNC_OP_INDEX = "INDEX";
    public static final String SYNC_OP_DELETE = "DELETE";

    /** 实体类型 */
    public static final String ENTITY_KNOWLEDGE_POINT = "knowledge_point";
    public static final String ENTITY_BOOK_CHAPTER = "book_chapter";
    public static final String ENTITY_COURSE_CHAPTER = "course_chapter";

    /** 上架状态值 */
    public static final String STATUS_ON = "上架";
    public static final String STATUS_OFF = "下架";

    /** 用户状态值 */
    public static final String USER_STATUS_ENABLED = "启用";
    public static final String USER_STATUS_DISABLED = "禁用";

    /** 角色值 */
    public static final String ROLE_LEARNER = "学习者";
    public static final String ROLE_TEACHER = "教师";
    public static final String ROLE_CONTENT_ADMIN = "内容管理员";
    public static final String ROLE_SYS_ADMIN = "系统管理员";

    /** 登录锁定 */
    public static final int DEFAULT_MAX_FAILURES = 5;
    public static final int DEFAULT_LOCK_MINUTES = 15;
    public static final int DEFAULT_SEARCH_HISTORY_MAX_SIZE = 10;
    public static final int DEFAULT_SEARCH_CACHE_TTL_SECONDS = 300;
}