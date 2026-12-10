package com.ckq.mobile.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * 本地缓存模型（design.md §6.3）
 * Room 实体，字段与后端 DTO 对应，新增本地管理字段。
 */

// ── 知识点缓存实体（§6.3.1）──
@Entity(tableName = "knowledge_point_cache")
data class KnowledgePointCache(
    @PrimaryKey
    @ColumnInfo(name = "知识点标识")
    val 知识点标识: String,
    @ColumnInfo(name = "知识点标题")
    val 知识点标题: String,
    @ColumnInfo(name = "所属领域标识")
    val 所属领域标识: String,
    @ColumnInfo(name = "所属领域名称")
    val 所属领域名称: String,
    @ColumnInfo(name = "所属课程标识")
    val 所属课程标识: String?,
    @ColumnInfo(name = "知识内容正文")
    val 知识内容正文: String,
    @ColumnInfo(name = "核心概念标签")
    val 核心概念标签: String,
    @ColumnInfo(name = "面包屑路径")
    val 面包屑路径: String,
    @ColumnInfo(name = "关联知识点列表")
    val 关联知识点列表: String,
    @ColumnInfo(name = "缓存时间")
    val 缓存时间: Long,
    @ColumnInfo(name = "缓存来源")
    val 缓存来源: String
)

// ── 章节缓存实体（§6.3.2）──
@Entity(tableName = "chapter_cache")
data class ChapterCache(
    @PrimaryKey
    @ColumnInfo(name = "章节标识")
    val 章节标识: String,
    @ColumnInfo(name = "著作标识")
    val 著作标识: String,
    @ColumnInfo(name = "章节标题")
    val 章节标题: String,
    @ColumnInfo(name = "正文HTML")
    val 正文HTML: String,
    @ColumnInfo(name = "高亮片段")
    val 高亮片段: String,
    @ColumnInfo(name = "面包屑")
    val 面包屑: String,
    @ColumnInfo(name = "缓存时间")
    val 缓存时间: Long,
    @ColumnInfo(name = "缓存来源")
    val 缓存来源: String
)

// ── 课程章节缓存实体（§6.3.3）──
@Entity(tableName = "course_chapter_cache")
data class CourseChapterCache(
    @PrimaryKey
    @ColumnInfo(name = "章节标识")
    val 章节标识: String,
    @ColumnInfo(name = "课程标识")
    val 课程标识: String,
    @ColumnInfo(name = "章节标题")
    val 章节标题: String,
    @ColumnInfo(name = "层级")
    val 层级: Int,
    @ColumnInfo(name = "章节内容")
    val 章节内容: String,
    @ColumnInfo(name = "子章节")
    val 子章节: String,
    @ColumnInfo(name = "缓存时间")
    val 缓存时间: Long
)

// ── 阅读偏好实体（§6.3.4）──
@Entity(tableName = "reading_preference")
data class ReadingPreference(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String = "default",
    @ColumnInfo(name = "字号档位")
    val 字号档位: String,
    @ColumnInfo(name = "阅读方向")
    val 阅读方向: String,
    @ColumnInfo(name = "最后著作标识")
    val 最后著作标识: String?,
    @ColumnInfo(name = "最后章节标识")
    val 最后章节标识: String?,
    @ColumnInfo(name = "更新时间")
    val 更新时间: Long
)

/**
 * Room TypeConverters：复杂类型 ↔ JSON 字符串。
 */
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(list: List<String>?): String = gson.toJson(list)

    @TypeConverter
    fun toStringList(json: String): List<String> =
        if (json.isEmpty()) emptyList() else gson.fromJson(json, object : TypeToken<List<String>>() {}.type)

    @TypeConverter
    fun fromBreadcrumbList(list: List<BreadcrumbItem>?): String = gson.toJson(list)

    @TypeConverter
    fun toBreadcrumbList(json: String): List<BreadcrumbItem> =
        if (json.isEmpty()) emptyList() else gson.fromJson(json, object : TypeToken<List<BreadcrumbItem>>() {}.type)

    @TypeConverter
    fun fromKpRefList(list: List<KnowledgePointRefDTO>?): String = gson.toJson(list)

    @TypeConverter
    fun toKpRefList(json: String): List<KnowledgePointRefDTO> =
        if (json.isEmpty()) emptyList() else gson.fromJson(json, object : TypeToken<List<KnowledgePointRefDTO>>() {}.type)

    @TypeConverter
    fun fromCourseChapterNodeList(list: List<CourseChapterNode>?): String = gson.toJson(list)

    @TypeConverter
    fun toCourseChapterNodeList(json: String): List<CourseChapterNode> =
        if (json.isEmpty()) emptyList() else gson.fromJson(json, object : TypeToken<List<CourseChapterNode>>() {}.type)
}
