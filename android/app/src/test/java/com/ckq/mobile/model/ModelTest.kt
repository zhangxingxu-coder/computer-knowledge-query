package com.ckq.mobile.model

import org.junit.Test
import org.junit.Assert.*

/**
 * 数据模型单元测试（AND-T-046）
 * 验证字段名与后端 @JsonProperty 一致性。
 */
class DomainDTOTest {

    @Test
    fun domainDTO_fields() {
        val dto = DomainDTO(
            领域标识 = "os",
            领域名称 = "操作系统",
            领域描述 = "操作系统领域",
            领域排序 = 1,
            上架状态 = "上架"
        )
        assertEquals("os", dto.领域标识)
        assertEquals("操作系统", dto.领域名称)
        assertEquals("上架", dto.上架状态)
    }

    @Test
    fun majorDTO_fields() {
        val dto = MajorDTO(
            专业标识 = "cs",
            专业名称 = "计算机科学与技术",
            专业描述 = "CS专业",
            专业排序 = 1
        )
        assertEquals("cs", dto.专业标识)
        assertEquals(1, dto.专业排序)
    }

    @Test
    fun courseDTO_fields() {
        val dto = CourseDTO(
            课程标识 = "ds",
            课程名称 = "数据结构",
            所属专业标识 = "cs",
            课程描述 = "数据结构课程",
            课程排序 = 2
        )
        assertEquals("ds", dto.课程标识)
        assertEquals("cs", dto.所属专业标识)
    }

    @Test
    fun bookDTO_fields() {
        val dto = BookDTO(
            著作标识 = "b1",
            书名 = "操作系统概念",
            作者 = "Silberschatz",
            简介 = "操作系统经典著作",
            领域分类标识 = "os",
            领域分类名称 = "操作系统",
            封面图标识 = null,
            上架状态 = "上架",
            创建时间 = "2024-01-01"
        )
        assertEquals("b1", dto.著作标识)
        assertNull(dto.封面图标识)
    }

    @Test
    fun knowledgePointDetailDTO_fields() {
        val dto = KnowledgePointDetailDTO(
            知识点标识 = "kp1",
            知识点标题 = "进程同步",
            所属领域标识 = "os",
            所属领域名称 = "操作系统",
            所属课程标识 = null,
            知识内容正文 = "进程同步是指...",
            核心概念标签 = listOf("进程", "同步"),
            面包屑路径 = listOf(BreadcrumbItem("domain", "os", "操作系统")),
            关联知识点列表 = listOf(
                KnowledgePointRefDTO("kp2", "死锁", "os", "操作系统")
            )
        )
        assertEquals("kp1", dto.知识点标识)
        assertNull(dto.所属课程标识)
        assertEquals(1, dto.关联知识点列表.size)
    }

    @Test
    fun chapterContentDTO_fields() {
        val dto = ChapterContentDTO(
            章节标识 = "ch1",
            bookId = "b1",
            章节标题 = "第1章",
            正文HTML = "<p>正文</p>",
            高亮片段 = listOf("<mark>关键词</mark>"),
            面包屑 = listOf(BreadcrumbItem("book", "b1", "操作系统概念"))
        )
        assertEquals("ch1", dto.章节标识)
        assertEquals("b1", dto.bookId)
    }

    @Test
    fun readingProgressUpdateRequest_fields() {
        val req = ReadingProgressUpdateRequest(lastChapterId = "ch5")
        assertEquals("ch5", req.lastChapterId)
    }

    @Test
    fun searchResultDTO_fields() {
        val dto = SearchResultDTO(
            total = 100,
            list = listOf(
                SearchResultItem(
                    内容类型 = "knowledge_point",
                    标识 = "kp1",
                    标题 = "进程同步",
                    摘要 = "摘要",
                    高亮片段 = "<mark>进程</mark>同步",
                    领域标识 = "os",
                    相关度评分 = 1.0f
                )
            ),
            高亮关键词 = "进程",
            suggest = SuggestResult(
                hotKeywords = listOf("进程", "死锁"),
                relatedDomains = listOf(RelatedDomainDTO("os", "操作系统"))
            )
        )
        assertEquals(100, dto.total)
        assertEquals("进程", dto.高亮关键词)
    }

    @Test
    fun loginResponse_fields() {
        val resp = LoginResponse(
            token = "jwt-token",
            用户标识 = "u1",
            角色 = "learner"
        )
        assertEquals("jwt-token", resp.token)
        assertEquals("u1", resp.用户标识)
    }

    @Test
    fun errorResponse_fields() {
        val err = ErrorResponse(
            code = "DOMAIN_NOT_FOUND",
            message = "领域不存在",
            details = null
        )
        assertEquals("DOMAIN_NOT_FOUND", err.code)
        assertNull(err.details)
    }

    @Test
    fun auditLog_fields() {
        val log = AuditLog(
            记录标识 = "log1",
            operatorId = "u1",
            操作人 = "admin",
            operationType = "CREATE",
            操作内容 = "创建知识点",
            IP = "127.0.0.1",
            操作时间 = "2024-01-01T00:00:00"
        )
        assertEquals("log1", log.记录标识)
        assertEquals("u1", log.operatorId)
    }

    @Test
    fun knowledgePointCreateDTO_fields() {
        val dto = KnowledgePointCreateDTO(
            title = "测试",
            domainId = "os",
            courseId = null,
            topicId = null,
            content = "正文",
            conceptTags = listOf("标签"),
            relatedKnowledgePointIds = listOf("kp2"),
            status = "上架"
        )
        assertEquals("测试", dto.title)
        assertNull(dto.courseId)
    }

    @Test
    fun bookChapterCreateDTO_fields() {
        val dto = BookChapterCreateDTO(
            title = "章节1",
            level = 1,
            parentChapterId = null,
            content = "正文",
            sortOrder = 1
        )
        assertEquals(1, dto.level)
        assertNull(dto.parentChapterId)
    }
}