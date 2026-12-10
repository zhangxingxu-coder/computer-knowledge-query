package com.ckq.mobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ckq.mobile.model.ChapterCache

/**
 * 章节缓存 DAO（AND-T-007）
 */
@Dao
interface ChapterCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: ChapterCache)

    @Query("SELECT * FROM chapter_cache WHERE `章节标识` = :id")
    suspend fun getById(id: String): ChapterCache?

    @Query("SELECT * FROM chapter_cache WHERE `著作标识` = :bookId ORDER BY `缓存时间` ASC")
    suspend fun getByBookId(bookId: String): List<ChapterCache>

    @Query("SELECT * FROM chapter_cache ORDER BY `缓存时间` ASC")
    suspend fun getAll(): List<ChapterCache>

    @Query("DELETE FROM chapter_cache WHERE `章节标识` = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM chapter_cache")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM chapter_cache")
    suspend fun count(): Int

    @Query("DELETE FROM chapter_cache WHERE `章节标识` IN (SELECT `章节标识` FROM chapter_cache ORDER BY `缓存时间` ASC LIMIT :count)")
    suspend fun deleteOldest(count: Int)
}
