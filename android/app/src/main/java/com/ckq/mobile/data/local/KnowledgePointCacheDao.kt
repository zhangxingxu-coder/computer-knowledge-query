package com.ckq.mobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ckq.mobile.model.KnowledgePointCache

/**
 * 知识点缓存 DAO（AND-T-007）
 */
@Dao
interface KnowledgePointCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: KnowledgePointCache)

    @Query("SELECT * FROM knowledge_point_cache WHERE `知识点标识` = :id")
    suspend fun getById(id: String): KnowledgePointCache?

    @Query("SELECT * FROM knowledge_point_cache ORDER BY `缓存时间` ASC")
    suspend fun getAll(): List<KnowledgePointCache>

    @Query("DELETE FROM knowledge_point_cache WHERE `知识点标识` = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM knowledge_point_cache")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM knowledge_point_cache")
    suspend fun count(): Int

    @Query("DELETE FROM knowledge_point_cache WHERE `知识点标识` IN (SELECT `知识点标识` FROM knowledge_point_cache ORDER BY `缓存时间` ASC LIMIT :count)")
    suspend fun deleteOldest(count: Int)
}
