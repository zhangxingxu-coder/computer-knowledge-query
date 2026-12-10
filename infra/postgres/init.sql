-- =============================================================
-- PostgreSQL 16 容器初始化脚本
-- 创建应用用户、数据库并执行建表 DDL、表级授权与种子数据
-- 由 Docker postgres 入口在首次启动时执行
-- =============================================================

-- 创建应用用户（幂等）
DO $$
BEGIN
   IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'ckq_app') THEN
      CREATE ROLE ckq_app LOGIN PASSWORD 'ckq_app_pass';
   ELSE
      ALTER ROLE ckq_app WITH LOGIN PASSWORD 'ckq_app_pass';
   END IF;
END $$;

-- 创建数据库（幂等）
SELECT 'CREATE DATABASE ckq OWNER ckq_app'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'ckq')\gexec

-- 切换到 ckq 数据库
\connect ckq

-- 授予数据库与模式权限
GRANT ALL PRIVILEGES ON DATABASE ckq TO ckq_app;
GRANT ALL ON SCHEMA public TO ckq_app;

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
    payload       TEXT        NOT NULL,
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
-- 表级授权：ckq_app 需要 CRUD 全部实体表
GRANT ALL ON ALL TABLES IN SCHEMA public TO ckq_app;
GRANT ALL ON ALL SEQUENCES IN SCHEMA public TO ckq_app;

-- 默认权限：后续新建表自动授权
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO ckq_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO ckq_app;

-- =============================================================
-- 计算机知识查询软件 种子数据
-- CO-02: ≥10 万条目；CO-03: 8 领域；CO-04: 5 专业；FR-03.1: ≥10 著作
-- 同步写入 PostgreSQL，并生成 ES 索引同步消息（由 IndexSyncConsumer 异步同步）
-- 注意：本脚本需在 schema.sql 建表之后执行
-- =============================================================

-- ---------- 1. 领域（8 个，FR-01.1 / CO-03） ----------
INSERT INTO domain (domain_id, domain_name, description, sort_order, status) VALUES
('D001', '操作系统', '研究计算机系统资源管理、进程调度、内存管理、文件系统等核心机制', 1, '上架'),
('D002', '计算机网络', '研究计算机之间数据传输、协议体系、网络架构与通信原理', 2, '上架'),
('D003', '数据结构', '研究数据的组织、存储与操作方式，包括线性表、树、图等结构', 3, '上架'),
('D004', '算法', '研究问题求解的步骤与方法，包括排序、搜索、动态规划等', 4, '上架'),
('D005', '数据库', '研究数据的持久化存储、查询、事务管理与数据库设计', 5, '上架'),
('D006', '编译原理', '研究程序设计语言的编译过程，包括词法分析、语法分析、代码生成', 6, '上架'),
('D007', '人工智能', '研究智能行为模拟、机器学习、知识表示与推理等', 7, '上架'),
('D008', '软件工程', '研究软件开发的方法学、过程管理、质量保证与项目管理', 8, '上架');

-- ---------- 2. 专业（5 个，FR-02.1 / CO-04） ----------
INSERT INTO major (major_id, major_name, description, sort_order) VALUES
('M001', '计算机科学与技术', '计算机科学与技术专业，涵盖计算机系统结构与软件理论', 1),
('M002', '软件工程', '软件工程专业，聚焦软件开发方法与工程管理', 2),
('M003', '网络工程', '网络工程专业，聚焦计算机网络与通信工程', 3),
('M004', '信息安全', '信息安全专业，聚焦信息系统安全与密码学', 4),
('M005', '数据科学与大数据技术', '数据科学与大数据技术专业，聚焦数据分析与处理', 5);

-- ---------- 3. 课程（每专业 ≥6 门，FR-02.2） ----------
INSERT INTO course (course_id, course_name, major_id, description, sort_order) VALUES
-- 计算机科学与技术
('C001', '操作系统', 'M001', '操作系统原理与设计', 1),
('C002', '数据结构', 'M001', '数据结构基础', 2),
('C003', '计算机网络', 'M001', '计算机网络原理', 3),
('C004', '计算机组成原理', 'M001', '计算机硬件组成', 4),
('C005', '数据库原理', 'M001', '数据库系统原理', 5),
('C006', '软件工程', 'M001', '软件工程导论', 6),
-- 软件工程
('C007', '软件工程导论', 'M002', '软件工程基础', 1),
('C008', '面向对象程序设计', 'M002', '面向对象方法', 2),
('C009', 'UML建模', 'M002', '统一建模语言', 3),
('C010', '软件测试', 'M002', '软件测试技术', 4),
('C011', '软件项目管理', 'M002', '项目管理方法', 5),
('C012', '设计模式', 'M002', '软件设计模式', 6),
-- 网络工程
('C013', '计算机网络', 'M003', '网络工程基础', 1),
('C014', '网络工程', 'M003', '网络工程设计', 2),
('C015', '路由与交换', 'M003', '路由交换技术', 3),
('C016', '网络安全', 'M003', '网络安全技术', 4),
('C017', '网络编程', 'M003', '网络程序设计', 5),
('C018', '无线网络', 'M003', '无线通信网络', 6),
-- 信息安全
('C019', '密码学', 'M004', '密码学原理', 1),
('C020', '网络安全', 'M004', '网络安全防护', 2),
('C021', '信息系统安全', 'M004', '信息系统安全', 3),
('C022', '安全协议', 'M004', '安全协议分析', 4),
('C023', '渗透测试', 'M004', '渗透测试方法', 5),
('C024', '安全运维', 'M004', '安全运维管理', 6),
-- 数据科学与大数据技术
('C025', '数据结构', 'M005', '数据结构基础', 1),
('C026', 'Python程序设计', 'M005', 'Python语言', 2),
('C027', '大数据技术', 'M005', '大数据处理框架', 3),
('C028', '机器学习', 'M005', '机器学习方法', 4),
('C029', '数据挖掘', 'M005', '数据挖掘技术', 5),
('C030', '分布式系统', 'M005', '分布式计算', 6);

-- ---------- 4. 知识主题（支撑 FR-01.2 层级树） ----------
INSERT INTO knowledge_topic (topic_id, topic_name, domain_id, parent_topic_id, level, sort_order) VALUES
-- 操作系统领域
('T001', '进程管理', 'D001', NULL, 1, 1),
('T002', '进程同步', 'D001', 'T001', 2, 1),
('T003', '死锁', 'D001', 'T001', 2, 2),
('T004', '内存管理', 'D001', NULL, 1, 2),
('T005', '虚拟内存', 'D001', 'T004', 2, 1),
('T006', '文件系统', 'D001', NULL, 1, 3),
('T007', 'I/O管理', 'D001', NULL, 1, 4),
-- 数据结构领域
('T008', '线性结构', 'D003', NULL, 1, 1),
('T009', '树', 'D003', NULL, 1, 2),
('T010', '图', 'D003', NULL, 1, 3),
-- 计算机网络领域
('T011', '物理层', 'D002', NULL, 1, 1),
('T012', '数据链路层', 'D002', NULL, 1, 2),
('T013', '传输层', 'D002', NULL, 1, 3);

-- ---------- 5. 著作（10 本，FR-03.1） ----------
INSERT INTO book (book_id, title, author, summary, domain_id, cover_image_id, status, created_at) VALUES
('B001', '操作系统概念', 'Silberschatz', '操作系统经典教材，全面阐述进程管理、内存管理、文件系统等核心内容', 'D001', NULL, '上架', NOW()),
('B002', '现代操作系统', 'Tanenbaum', '现代操作系统原理与实践，涵盖进程、内存、文件与安全', 'D001', NULL, '上架', NOW()),
('B003', '计算机网络：自顶向下方法', 'Kurose', '计算机网络经典教材，自顶向下讲解网络协议体系', 'D002', NULL, '上架', NOW()),
('B004', 'TCP/IP详解', 'Stevens', 'TCP/IP协议栈权威详解，深入协议实现细节', 'D002', NULL, '上架', NOW()),
('B005', '算法导论', 'CLRS', '算法领域经典著作，全面覆盖算法设计与分析', 'D004', NULL, '上架', NOW()),
('B006', '数据结构与算法分析', 'Weiss', '数据结构与算法分析的经典教材', 'D003', NULL, '上架', NOW()),
('B007', '数据库系统概念', 'Silberschatz', '数据库系统经典教材，涵盖关系模型与事务管理', 'D005', NULL, '上架', NOW()),
('B008', '编译原理', 'Aho', '编译原理经典教材，俗称龙书', 'D006', NULL, '上架', NOW()),
('B009', '人工智能：一种现代方法', 'Russell', '人工智能领域权威教材', 'D007', NULL, '上架', NOW()),
('B010', '人月神话', 'Brooks', '软件工程经典著作，探讨软件项目管理', 'D008', NULL, '上架', NOW());

-- ---------- 6. 著作章节（支撑 FR-03.3/FR-03.4 目录树） ----------
INSERT INTO book_chapter (chapter_id, book_id, title, level, parent_chapter_id, content, sort_order) VALUES
-- 操作系统概念
('CH001', 'B001', '第一章 操作系统概述', 1, NULL, '操作系统是计算机系统的核心软件，负责管理硬件资源并为用户程序提供服务。本章介绍操作系统的定义、功能与发展历程。', 1),
('CH002', 'B001', '第二章 进程管理', 1, NULL, '进程是程序的一次执行过程。本章介绍进程的概念、状态转换、进程控制块以及进程调度算法。', 2),
('CH003', 'B001', '2.1 进程同步', 2, 'CH002', '进程同步是协调多个进程执行顺序的机制。本章介绍临界区问题、信号量机制与经典同步问题。', 1),
('CH004', 'B001', '2.2 死锁', 2, 'CH002', '死锁是多个进程相互等待资源而无法继续执行的状态。本章介绍死锁的预防、避免与检测。', 2),
('CH005', 'B001', '第三章 内存管理', 1, NULL, '内存管理负责内存的分配与回收。本章介绍连续内存分配、分页与分段机制。', 3),
-- 现代操作系统
('CH006', 'B002', '第一章 计算机系统概述', 1, NULL, '计算机系统由硬件、操作系统与应用程序组成。本章概述系统结构。', 1),
('CH007', 'B002', '第二章 进程与线程', 1, NULL, '进程与线程是系统执行的基本单位。本章比较进程与线程的异同。', 2),
-- 算法导论
('CH008', 'B005', '第一章 算法基础', 1, NULL, '算法是问题求解的步骤描述。本章介绍算法分析与复杂度。', 1),
('CH009', 'B005', '第二章 排序算法', 1, NULL, '排序是将数据按特定顺序排列。本章介绍插入排序、归并排序与快速排序。', 2),
('CH010', 'B005', '2.1 快速排序', 2, 'CH009', '快速排序采用分治策略，通过基准元素划分数组实现高效排序。', 1),
-- 计算机网络
('CH011', 'B003', '第一章 计算机网络概述', 1, NULL, '计算机网络将分散的计算机系统连接起来实现资源共享。本章概述网络体系结构。', 1),
('CH012', 'B003', '第二章 应用层', 1, NULL, '应用层为用户提供网络服务。本章介绍HTTP、DNS等协议。', 2),
-- TCP/IP详解
('CH013', 'B004', '第一章 引言', 1, NULL, 'TCP/IP是互联网的核心协议栈。本章概述协议分层。', 1),
('CH014', 'B004', '第二章 链路层', 1, NULL, '链路层负责相邻节点间的数据传输。本章介绍以太网与ARP。', 2),
-- 数据结构与算法分析
('CH015', 'B006', '第一章 数据结构概述', 1, NULL, '数据结构是数据的组织方式。本章概述基本数据结构。', 1),
('CH016', 'B006', '第二章 树', 1, NULL, '树是层次型数据结构。本章介绍二叉树与平衡树。', 2),
-- 数据库系统概念
('CH017', 'B007', '第一章 关系数据库', 1, NULL, '关系数据库以关系模型组织数据。本章介绍关系模型基础。', 1),
('CH018', 'B007', '第二章 SQL', 1, NULL, 'SQL是结构化查询语言。本章介绍数据定义与操作。', 2),
-- 编译原理
('CH019', 'B008', '第一章 编译器概述', 1, NULL, '编译器将源程序翻译为目标程序。本章概述编译过程。', 1),
('CH020', 'B008', '第二章 词法分析', 1, NULL, '词法分析将源代码转换为记号序列。本章介绍正则表达式与有限自动机。', 2),
-- 人工智能
('CH021', 'B009', '第一章 人工智能概述', 1, NULL, '人工智能研究智能行为的模拟。本章概述AI领域。', 1),
-- 人月神话
('CH022', 'B010', '第一章 人月神话', 1, NULL, '软件项目管理中，人月是工作量单位。本章探讨项目延期原因。', 1);

-- ---------- 7. 知识点（10 万条，CO-02 / NFR-01.4） ----------
INSERT INTO knowledge_point (knowledge_point_id, title, domain_id, course_id, topic_id, content, concept_tags, related_knowledge_point_ids, status, created_at, updated_at)
WITH domain_arr AS (
    SELECT array_agg(domain_id ORDER BY domain_id) AS ids,
           array_agg(domain_name ORDER BY domain_id) AS names,
           count(*) AS cnt
    FROM domain
),
course_arr AS (
    SELECT array_agg(course_id ORDER BY course_id) AS ids, count(*) AS cnt
    FROM course
),
topic_arr AS (
    SELECT array_agg(topic_id ORDER BY topic_id) AS ids, count(*) AS cnt
    FROM knowledge_topic
)
SELECT
    'KP' || to_char(g, 'FM00000000'),
    '知识点-' || g::text,
    d.ids[(g % d.cnt) + 1],
    c.ids[(g % c.cnt) + 1],
    t.ids[(g % t.cnt) + 1],
    d.names[(g % d.cnt) + 1] || ' 领域知识点-' || g::text || ' 的正文内容，涵盖核心概念与原理说明，用于全文检索测试与知识浏览。',
    '["核心概念","知识点"]',
    NULL,
    '上架',
    NOW(),
    NOW()
FROM generate_series(1, 100000) AS g
CROSS JOIN domain_arr d
CROSS JOIN course_arr c
CROSS JOIN topic_arr t;

-- ---------- 8. ES 索引同步消息（知识点，10 万条，R-01） ----------
INSERT INTO index_sync_message (message_id, operation_type, entity_type, entity_id, payload, status, retry_count, created_at, updated_at)
WITH domain_arr AS (
    SELECT array_agg(domain_id ORDER BY domain_id) AS ids,
           array_agg(domain_name ORDER BY domain_id) AS names,
           count(*) AS cnt
    FROM domain
),
course_arr AS (
    SELECT array_agg(course_id ORDER BY course_id) AS ids, count(*) AS cnt
    FROM course
)
SELECT
    'SM' || to_char(g, 'FM00000000'),
    'INDEX',
    'knowledge_point',
    'KP' || to_char(g, 'FM00000000'),
    jsonb_build_object(
        'knowledge_point_id', 'KP' || to_char(g, 'FM00000000'),
        'title', '知识点-' || g::text,
        'content', d.names[(g % d.cnt) + 1] || ' 领域知识点-' || g::text || ' 的正文内容，涵盖核心概念与原理说明，用于全文检索测试与知识浏览。',
        'domain_id', d.ids[(g % d.cnt) + 1],
        'domain_name', d.names[(g % d.cnt) + 1],
        'course_id', c.ids[(g % c.cnt) + 1],
        'course_name', NULL,
        'type', 'knowledge_point',
        'status', '上架',
        'updated_at', to_char(NOW(), 'yyyy-MM-dd HH:mm:ss')
    )::text,
    'PENDING',
    0,
    NOW(),
    NOW()
FROM generate_series(1, 100000) AS g
CROSS JOIN domain_arr d
CROSS JOIN course_arr c;

-- ---------- 9. ES 索引同步消息（著作章节，R-01） ----------
INSERT INTO index_sync_message (message_id, operation_type, entity_type, entity_id, payload, status, retry_count, created_at, updated_at)
SELECT
    'SMBC' || bc.chapter_id,
    'INDEX',
    'book_chapter',
    bc.chapter_id,
    jsonb_build_object(
        'chapter_id', bc.chapter_id,
        'book_id', bc.book_id,
        'book_title', b.title,
        'title', bc.title,
        'content', bc.content,
        'domain_id', b.domain_id,
        'domain_name', (SELECT domain_name FROM domain WHERE domain_id = b.domain_id),
        'level', bc.level,
        'parent_chapter_id', bc.parent_chapter_id,
        'sort_order', bc.sort_order,
        'type', 'book_chapter',
        'status', b.status,
        'updated_at', to_char(NOW(), 'yyyy-MM-dd HH:mm:ss')
    )::text,
    'PENDING',
    0,
    NOW(),
    NOW()
FROM book_chapter bc
JOIN book b ON bc.book_id = b.book_id;

-- ---------- 10. 初始用户（系统管理员 + 内容管理员 + 教师 + 学习者） ----------
-- 密码哈希为 bcrypt 加盐哈希（公认哈希 $2a$10$... 对应密码 "password"，生产环境请修改）
INSERT INTO ck_user (user_id, username, password_hash, role, status, created_at) VALUES
('U001', 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq6G8V8eJN7UvQ3bK6e6Y7w8vXyZ0m', '系统管理员', '启用', NOW()),
('U002', 'content_admin', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq6G8V8eJN7UvQ3bK6e6Y7w8vXyZ0m', '内容管理员', '启用', NOW()),
('U003', 'teacher', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq6G8V8eJN7UvQ3bK6e6Y7w8vXyZ0m', '教师', '启用', NOW()),
('U004', 'learner', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq6G8V8eJN7UvQ3bK6e6Y7w8vXyZ0m', '学习者', '启用', NOW());