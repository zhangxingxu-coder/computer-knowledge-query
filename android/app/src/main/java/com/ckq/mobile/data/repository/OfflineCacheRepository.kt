package com.ckq.mobile.data.repository

import com.ckq.mobile.data.local.ChapterCacheDao
import com.ckq.mobile.data.local.CourseChapterCacheDao
import com.ckq.mobile.data.local.KnowledgePointCacheDao
import com.ckq.mobile.data.local.ReadingPreferenceDao
import com.ckq.mobile.model.ChapterCache
import com.ckq.mobile.model.CourseChapterCache
import com.ckq.mobile.model.KnowledgePointCache
import com.ckq.mobile.model.ReadingPreference
import com.ckq.mobile.platform.RoomUtil
import com.ktq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 离线缓存 Repository（AND-T-016）
 * 封装本地缓存 CRUD，基于 Room DAO。
 * 满足 MFR-01.4/02.3/03.6 离线缓存、R-M07 LRU 淘汰。
 */
@Singleton
class OfflineCacheRepository @Inject constructor(
    private val roomUtil: RoomUtil,
    private val knowledgePointCacheDao: KnowledgePointCacheDao,
    private val chapterCacheDao: ChapterCacheDao,
    private val courseChapterCacheDao: CourseChapterCacheDao,
    private val readingPreferenceDao: ReadingPreferenceDao
) {

    // ── 知识点缓存 ──
    suspend fun saveKnowledgePointCache(cache: KnowledgePointCache) {
        knowledgePointCacheDao.insert(cache)
        roomUtil.enforceLruLimit()
        Logger.info("OfflineCache", "saved knowledge point cache: ${cache.知识点标识}")
    }

    suspend fun getKnowledgePointCache(id: String): KnowledgePointCache? =
        knowledgePointCacheDao.getById(id)

    // ── 章节缓存 ──
    suspend fun saveChapterCache(cache: ChapterCache) {
        chapterCacheDao.insert(cache)
        roomUtil.enforceLruLimit()
        Logger.info("OfflineCache", "saved chapter cache: ${cache.章节标识}")
    }

    suspend fun getChapterCache(id: String): ChapterCache? =
        chapterCacheDao.getById(id)

    suspend fun getChaptersByBookId(bookId: String): List<ChapterCache> =
        chapterCacheDao.getByBookId(bookId)

    // ── 课程章节缓存 ──
    suspend fun saveCourseChapterCache(cache: CourseChapterCache) {
        courseChapterCacheDao.insert(cache)
        roomUtil.enforceLruLimit()
        Logger.info("OfflineCache", "saved course chapter cache: ${cache.章节标识}")
    }

    suspend fun getCourseChapterCache(id: String): CourseChapterCache? =
        courseChapterCacheDao.getById(id)

    suspend fun getCourseChapterByCourseId(courseId: String): CourseChapterCache? =
        courseChapterCacheDao.getByCourseId(courseId)

    // ── 阅读偏好 ──
    suspend fun saveReadingPreference(preference: ReadingPreference) {
        readingPreferenceDao.insert(preference)
        Logger.info("OfflineCache", "saved reading preference")
    }

    suspend fun getReadingPreference(): ReadingPreference? =
        readingPreferenceDao.get()

    // ── 清空 ──
    suspend fun clearAll() {
        knowledgePointCacheDao.deleteAll()
        chapterCacheDao.deleteAll()
        courseChapterCacheDao.deleteAll()
        readingPreferenceDao.deleteAll()
        Logger.info("OfflineCache", "cleared all cache")
    }
}
