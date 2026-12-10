package com.ckq.mobile.platform

import android.content.Context
import androidx.room.Room
import com.ckq.mobile.data.local.AppDatabase
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room 数据库封装（AND-T-007 / 平台层）
 * 提供建表/增删改查/事务，用于离线缓存（MFR-01.4/02.3/03.6）。
 * 实现 LRU 淘汰策略（R-M07 缓存容量管理）。
 */
@Singleton
class RoomUtil @Inject constructor(
    private val context: Context
) {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DB_NAME)
            .fallbackToDestructiveMigration()
            .build()
    }

    /**
     * LRU 淘汰：当缓存条数超过阈值时，删除最旧的条目。
     */
    suspend fun enforceLruLimit() {
        val db = database
        val kpCount = db.knowledgePointCacheDao().count()
        if (kpCount > AppDatabase.MAX_CACHE_SIZE) {
            db.knowledgePointCacheDao().deleteOldest(kpCount - AppDatabase.MAX_CACHE_SIZE)
        }
        val chapterCount = db.chapterCacheDao().count()
        if (chapterCount > AppDatabase.MAX_CACHE_SIZE) {
            db.chapterCacheDao().deleteOldest(chapterCount - AppDatabase.MAX_CACHE_SIZE)
        }
        val courseCount = db.courseChapterCacheDao().count()
        if (courseCount > AppDatabase.MAX_CACHE_SIZE) {
            db.courseChapterCacheDao().deleteOldest(courseCount - AppDatabase.MAX_CACHE_SIZE)
        }
    }
}
