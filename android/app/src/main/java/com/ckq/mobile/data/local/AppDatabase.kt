package com.ckq.mobile.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ckq.mobile.model.ChapterCache
import com.ckq.mobile.model.CourseChapterCache
import com.ckq.mobile.model.KnowledgePointCache
import com.ckq.mobile.model.ReadingPreference

/**
 * Room 数据库（AND-T-007）
 * 四张本地缓存表：KnowledgePointCache、ChapterCache、CourseChapterCache、ReadingPreference。
 */
@Database(
    entities = [
        KnowledgePointCache::class,
        ChapterCache::class,
        CourseChapterCache::class,
        ReadingPreference::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(com.ckq.mobile.model.Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun knowledgePointCacheDao(): KnowledgePointCacheDao
    abstract fun chapterCacheDao(): ChapterCacheDao
    abstract fun courseChapterCacheDao(): CourseChapterCacheDao
    abstract fun readingPreferenceDao(): ReadingPreferenceDao

    companion object {
        const val DB_NAME = "ckq_cache.db"
        const val MAX_CACHE_SIZE = 200 // LRU 淘汰阈值（R-M07）
    }
}
