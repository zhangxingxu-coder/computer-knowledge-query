package com.ckq.mobile.utils

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.*
import org.junit.Test

/**
 * JSON 解析工具单元测试（AND-T-046）
 * 验证中文字段名映射到本地模型，零转换损耗（design.md §7.4）
 */
class JsonParserTest {

    private val gson = Gson()

    @Test
    fun fromJson_parsesDomainDTOWithChineseFields() {
        val json = """{"领域标识":"d1","领域名称":"操作系统","领域描述":"desc","领域排序":1,"上架状态":"上架"}"""
        val dto = gson.fromJson(json, com.ckq.mobile.model.DomainDTO::class.java)
        assertEquals("d1", dto.领域标识)
        assertEquals("操作系统", dto.领域名称)
        assertEquals(1, dto.领域排序)
        assertEquals("上架", dto.上架状态)
    }

    @Test
    fun fromJson_parsesKnowledgePointDetailDTOWithChineseFields() {
        val json = """{
            "知识点标识":"kp1","知识点标题":"进程同步",
            "所属领域标识":"d1","所属领域名称":"操作系统",
            "所属课程标识":null,"知识内容正文":"正文",
            "核心概念标签":["进程","同步"],
            "面包屑路径":[{"type":"domain","id":"d1","name":"操作系统"}],
            "关联知识点列表":[{"知识点标识":"kp2","知识点标题":"死锁","所属领域标识":"d1","所属领域名称":"操作系统"}]
        }"""
        val dto = gson.fromJson(json, com.ckq.mobile.model.KnowledgePointDetailDTO::class.java)
        assertEquals("kp1", dto.知识点标识)
        assertEquals("进程同步", dto.知识点标题)
        assertNull(dto.所属课程标识)
        assertEquals(2, dto.核心概念标签.size)
        assertEquals(1, dto.面包屑路径.size)
        assertEquals(1, dto.关联知识点列表.size)
        assertEquals("死锁", dto.关联知识点列表[0].知识点标题)
    }

    @Test
    fun fromJson_parsesChapterContentDTOWithMixedFields() {
        val json = """{
            "章节标识":"ch1","bookId":"b1","章节标题":"第一章",
            "正文HTML":"<p>内容</p>","高亮片段":["片段1"],"面包屑":[]
        }"""
        val dto = gson.fromJson(json, com.ckq.mobile.model.ChapterContentDTO::class.java)
        assertEquals("ch1", dto.章节标识)
        assertEquals("b1", dto.bookId)
        assertEquals("第一章", dto.章节标题)
        assertEquals("<p>内容</p>", dto.正文HTML)
        assertEquals(1, dto.高亮片段.size)
    }

    @Test
    fun fromJson_parsesSearchResultDTOWithEnglishTotalList() {
        val json = """{
            "total":100,
            "list":[{"内容类型":"knowledge_point","标识":"kp1","标题":"进程同步","摘要":"摘要","高亮片段":"片段","领域标识":"d1","相关度评分":0.95}],
            "高亮关键词":"进程",
            "suggest":{"hotKeywords":["死锁"],"relatedDomains":[{"domainId":"d1","domainName":"操作系统"}]}
        }"""
        val dto = gson.fromJson(json, com.ckq.mobile.model.SearchResultDTO::class.java)
        assertEquals(100, dto.total)
        assertEquals(1, dto.list.size)
        assertEquals("进程", dto.高亮关键词)
        assertNotNull(dto.suggest)
        assertEquals("死锁", dto.suggest!!.hotKeywords[0])
    }

    @Test
    fun fromJson_parsesLoginResponseWithEnglishToken() {
        val json = """{"token":"jwt-123","用户标识":"u1","角色":"admin"}"""
        val dto = gson.fromJson(json, com.ckq.mobile.model.LoginResponse::class.java)
        assertEquals("jwt-123", dto.token)
        assertEquals("u1", dto.用户标识)
        assertEquals("admin", dto.角色)
    }

    @Test
    fun fromJson_parsesAuditLogWithMixedFields() {
        val json = """{
            "记录标识":"log1","operatorId":"u1","操作人":"admin",
            "operationType":"CREATE","操作内容":"创建知识点",
            "IP":"127.0.0.1","操作时间":"2026-01-01"
        }"""
        val dto = gson.fromJson(json, com.ckq.mobile.model.AuditLog::class.java)
        assertEquals("log1", dto.记录标识)
        assertEquals("u1", dto.operatorId)
        assertEquals("admin", dto.操作人)
        assertEquals("CREATE", dto.operationType)
        assertEquals("127.0.0.1", dto.IP)
    }

    @Test
    fun fromJson_parsesIdResponseWithChineseField() {
        val json = """{"标识":"id001"}"""
        val dto = gson.fromJson(json, com.ckq.mobile.model.IdResponse::class.java)
        assertEquals("id001", dto.标识)
    }

    @Test
    fun fromJson_parsesErrorResponseWithEnglishFields() {
        val json = """{"code":"DOMAIN_NOT_FOUND","message":"领域不存在","details":null}"""
        val dto = gson.fromJson(json, com.ckq.mobile.model.ErrorResponse::class.java)
        assertEquals("DOMAIN_NOT_FOUND", dto.code)
        assertEquals("领域不存在", dto.message)
        assertNull(dto.details)
    }

    @Test
    fun fromJson_returnsNullOnInvalidJson() {
        val result = JsonParser.fromJson("not json", com.ckq.mobile.model.DomainDTO::class.java)
        assertNull(result)
    }

    @Test
    fun toJson_serializesObject() {
        val dto = com.ckq.mobile.model.DomainDTO("d1", "操作系统", "desc", 1, "上架")
        val json = JsonParser.toJson(dto)
        assertTrue(json.contains("操作系统"))
        assertTrue(json.contains("d1"))
    }

    @Test
    fun listFromJson_parsesArray() {
        val json = """[{"领域标识":"d1","领域名称":"操作系统","领域描述":"desc","领域排序":1,"上架状态":"上架"}]"""
        val list = JsonParser.listFromJson(json, com.ckq.mobile.model.DomainDTO::class.java)
        assertEquals(1, list.size)
        assertEquals("操作系统", list[0].领域名称)
    }

    @Test
    fun listFromJson_returnsEmptyOnInvalidJson() {
        val list = JsonParser.listFromJson("not json", com.ckq.mobile.model.DomainDTO::class.java)
        assertTrue(list.isEmpty())
    }

    @Test
    fun fromJson_withTypeToken_parsesGeneric() {
        val json = """[{"领域标识":"d1","领域名称":"操作系统","领域描述":"desc","领域排序":1,"上架状态":"上架"}]"""
        val type = object : TypeToken<List<com.ckq.mobile.model.DomainDTO>>() {}.type
        val list = JsonParser.fromJson(json, type)
        assertNotNull(list)
        assertEquals(1, list!!.size)
    }
}