package com.ckq.mobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ckq.mobile.model.CourseChapterCache

/**
 * 课程章节缓存 DAO（AND-T-007）
 */
@Dao
interface CourseChapterCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: CourseChapterCache)

    @Query("SELECT * FROM course_chapter_cache WHERE `章节标识` = :id")
    suspend fun getById(id: String): CourseChapterCache?

    @Query("SELECT * FROM course_chapter_cache WHERE `课程标识` = :courseId")
    suspend fun getByCourseId(courseId: String): CourseChapterCache?

    @Query("SELECT * FROM course_chapter_cache ORDER BY `缓存时间` ASC")
    suspend fun getAll(): List<CourseChapterCache>

    @Query("DELETE FROM course_chapter_cache WHERE `章节标识` = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM course_chapter_cache")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM course_chapter_cache")
    suspend fun count(): Int

    @Query("DELETE FROM course_chapter_cache WHERE `章节标识` IN (SELECT `章节标识` FROM course_chapter_cache ORDER BY `缓存时间` ASC LIMIT :count)")
    suspend fun deleteOldest(count: Int)
}
