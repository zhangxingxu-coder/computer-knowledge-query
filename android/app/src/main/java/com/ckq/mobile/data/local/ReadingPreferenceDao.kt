package com.ckq.mobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ckq.mobile.model.ReadingPreference

/**
 * 阅读偏好 DAO（AND-T-007）
 */
@Dao
interface ReadingPreferenceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preference: ReadingPreference)

    @Update
    suspend fun update(preference: ReadingPreference)

    @Query("SELECT * FROM reading_preference WHERE id = 'default'")
    suspend fun get(): ReadingPreference?

    @Query("DELETE FROM reading_preference")
    suspend fun deleteAll()
}
