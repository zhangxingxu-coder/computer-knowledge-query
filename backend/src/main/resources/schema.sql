-- =============================================================
-- 计算机知识查询软件 建表 DDL
-- 13 张表：11 张实体表 + audit_log + index_sync_message(本地消息表, R-01)
-- PostgreSQL 16
-- 注意：user 为 PostgreSQL 保留字，用户表命名为 ck_user
-- =============================================================

-- 领域
CREATE TABLE IF NOT EXISTS domain (
    domain_id      VARCHAR(64)  PRIMARY KEY,
    domain_name    VARCHAR(50)  NOT NULL,
    description    VARCHAR(500) NOT NULL,
    sort_order     INTEGER      NOT NULL,
    status         VARCHAR(16)  NOT NULL DEFAULT '上架',
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_domain_name UNIQUE (domain_name)
);

-- 专业
CREATE TABLE IF NOT EXISTS major (
    major_id       VARCHAR(64)  PRIMARY KEY,
    major_name     VARCHAR(50)  NOT NULL,
    description    VARCHAR(500) NOT NULL,
    sort_order     INTEGER      NOT NULL,
    CONSTRAINT uq_major_name UNIQUE (major_name)
);

-- 课程
CREATE TABLE IF NOT EXISTS course (
    course_id      VARCHAR(64)  PRIMARY KEY,
    course_name    VARCHAR(50)  NOT NULL,
    major_id       VARCHAR(64)  NOT NULL REFERENCES major(major_id),
    description    VARCHAR(500) NOT NULL,
    sort_order     INTEGER      NOT NULL,
    CONSTRAINT uq_course_name_per_major UNIQUE (course_name, major_id)
);

-- 知识主题
CREATE TABLE IF NOT EXISTS knowledge_topic (
    topic_id       VARCHAR(64)  PRIMARY KEY,
    topic_name     VARCHAR(100) NOT NULL,
    domain_id      VARCHAR(64)  NOT NULL REFERENCES domain(domain_id),
    parent_topic_id VARCHAR(64) REFERENCES knowledge_topic(topic_id),
    level          INTEGER      NOT NULL CHECK (level >= 1),
    sort_order     INTEGER      NOT NULL,
    CONSTRAINT uq_topic_name_per_domain_parent UNIQUE (topic_name, domain_id, parent_topic_id)
);

-- 知识点
CREATE TABLE IF NOT EXISTS knowledge_point (
    knowledge_point_id   VARCHAR(64) PRIMARY KEY,
    title                VARCHAR(100) NOT NULL,
    domain_id            VARCHAR(64)  NOT NULL REFERENCES domain(domain_id),
    course_id            VARCHAR(64)  REFERENCES course(course_id),
    topic_id             VARCHAR(64)  REFERENCES knowledge_topic(topic_id),
    content              TEXT         NOT NULL,
    concept_tags         TEXT,
    related_knowledge_point_ids TEXT,
    status               VARCHAR(16)  NOT NULL DEFAULT '上架',
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_kp_title_per_domain UNIQUE (title, domain_id)
);

-- 著作
CREATE TABLE IF NOT EXISTS book (
    book_id        VARCHAR(64)  PRIMARY KEY,
    title          VARCHAR(100) NOT NULL,
    author         VARCHAR(100) NOT NULL,
    summary        VARCHAR(2000) NOT NULL,
    domain_id      VARCHAR(64)  NOT NULL REFERENCES domain(domain_id),
    cover_image_id VARCHAR(64),
    status         VARCHAR(16)  NOT NULL DEFAULT '上架',
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_book_title_author UNIQUE (title, author)
);

-- 著作章节
CREATE TABLE IF NOT EXISTS book_chapter (
    chapter_id       VARCHAR(64) PRIMARY KEY,
    book_id          VARCHAR(64) NOT NULL REFERENCES book(book_id),
    title            VARCHAR(200) NOT NULL,
    level            INTEGER     NOT NULL CHECK (level >= 1),
    parent_chapter_id VARCHAR(64) REFERENCES book_chapter(chapter_id),
    content          TEXT        NOT NULL,
    sort_order       INTEGER     NOT NULL,
    CONSTRAINT uq_book_chapter_title_per_parent UNIQUE (title, book_id, parent_chapter_id)
);

-- 课程章节
CREATE TABLE IF NOT EXISTS course_chapter (
    chapter_id        VARCHAR(64) PRIMARY KEY,
    course_id         VARCHAR(64) NOT NULL REFERENCES course(course_id),
    title             VARCHAR(200) NOT NULL,
    level             INTEGER     NOT NULL CHECK (level >= 1),
    parent_chapter_id VARCHAR(64) REFERENCES course_chapter(chapter_id),
    content           TEXT,
    sort_order        INTEGER     NOT NULL,
    CONSTRAINT uq_course_chapter_title_per_parent UNIQUE (title, course_id, parent_chapter_id)
);

-- 用户（user 为保留字，命名 ck_user）
CREATE TABLE IF NOT EXISTS ck_user (
    user_id        VARCHAR(64)  PRIMARY KEY,
    username       VARCHAR(30)  NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    role           VARCHAR(32)  NOT NULL,
    status         VARCHAR(16)  NOT NULL DEFAULT '启用',
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_username UNIQUE (username)
);

-- 搜索历史
CREATE TABLE IF NOT EXISTS search_history (
    record_id    VARCHAR(64) PRIMARY KEY,
    user_id      VARCHAR(64) REFERENCES ck_user(user_id),
    keyword      VARCHAR(100) NOT NULL,
    searched_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_search_history_user_keyword UNIQUE (user_id, keyword)
);

-- 阅读进度
CREATE TABLE IF NOT EXISTS reading_progress (
    record_id      VARCHAR(64) PRIMARY KEY,
    user_id        VARCHAR(64) NOT NULL REFERENCES ck_user(user_id),
    book_id        VARCHAR(64) NOT NULL REFERENCES book(book_id),
    last_chapter_id VARCHAR(64) NOT NULL REFERENCES book_chapter(chapter_id),
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_reading_progress_user_book UNIQUE (user_id, book_id)
);

-- 审计日志（只追加不可删改）
CREATE TABLE IF NOT EXISTS audit_log (
    log_id            VARCHAR(64)  PRIMARY KEY,
    operator_id       VARCHAR(64)  NOT NULL,
    operator_name     VARCHAR(100) NOT NULL,
    operation_type    VARCHAR(32)  NOT NULL,
    operation_content TEXT         NOT NULL,
    ip_address        VARCHAR(64),
    operated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 本地消息表（ES 索引同步，R-01）
CREATE TABLE IF NOT EXISTS index_sync_message (
    message_id    VARCHAR(64) PRIMARY KEY,
    operation_type VARCHAR(32) NOT NULL,
    entity_type   VARCHAR(32) NOT NULL,
    entity_id     VARCHAR(64) NOT NULL,
    payload       TEXT,
    status        VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    retry_count   INTEGER     NOT NULL DEFAULT 0,
    created_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_kp_domain ON knowledge_point(domain_id);
CREATE INDEX IF NOT EXISTS idx_kp_course ON knowledge_point(course_id);
CREATE INDEX IF NOT EXISTS idx_kp_topic ON knowledge_point(topic_id);
CREATE INDEX IF NOT EXISTS idx_book_domain ON book(domain_id);
CREATE INDEX IF NOT EXISTS idx_book_chapter_book ON book_chapter(book_id);
CREATE INDEX IF NOT EXISTS idx_course_chapter_course ON course_chapter(course_id);
CREATE INDEX IF NOT EXISTS idx_course_major ON course(major_id);
CREATE INDEX IF NOT EXISTS idx_topic_domain ON knowledge_topic(domain_id);
CREATE INDEX IF NOT EXISTS idx_search_history_user ON search_history(user_id);
CREATE INDEX IF NOT EXISTS idx_reading_progress_user ON reading_progress(user_id);
CREATE INDEX IF NOT EXISTS idx_reading_progress_book ON reading_progress(book_id);
CREATE INDEX IF NOT EXISTS idx_sync_msg_status ON index_sync_message(status);
CREATE INDEX IF NOT EXISTS idx_audit_log_operated_at ON audit_log(operated_at);