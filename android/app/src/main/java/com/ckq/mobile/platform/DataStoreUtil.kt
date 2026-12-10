package com.ckq.mobile.platform

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "ckq_prefs")

/**
 * 轻量存储封装：DataStore Preferences（AND-T-006）
 * 提供键值存储/读取/删除/清空异步 API（Coroutines Flow）。
 * 用于阅读偏好（字号档位、阅读方向）、搜索历史、主题状态等轻量数据。
 */
@Singleton
class DataStoreUtil @Inject constructor(
    private val context: Context
) {
    private val store: DataStore<Preferences> = context.dataStore

    suspend fun putString(key: String, value: String) {
        store.edit { prefs ->
            prefs[stringPreferencesKey(key)] = value
        }
    }

    fun getStringFlow(key: String, default: String): Flow<String> =
        store.data.map { prefs ->
            prefs[stringPreferencesKey(key)] ?: default
        }

    suspend fun getString(key: String, default: String): String =
        try {
            store.data.map { prefs ->
                prefs[stringPreferencesKey(key)] ?: default
            }.first()
        } catch (_: IOException) {
            default
        }

    suspend fun putBoolean(key: String, value: Boolean) {
        store.edit { prefs ->
            prefs[booleanPreferencesKey(key)] = value
        }
    }

    fun getBooleanFlow(key: String, default: Boolean): Flow<Boolean> =
        store.data.map { prefs ->
            prefs[booleanPreferencesKey(key)] ?: default
        }

    suspend fun getBoolean(key: String, default: Boolean): Boolean =
        try {
            store.data.map { prefs ->
                prefs[booleanPreferencesKey(key)] ?: default
            }.first()
        } catch (_: IOException) {
            default
        }

    suspend fun remove(key: String) {
        store.edit { prefs ->
            prefs.remove(stringPreferencesKey(key))
        }
    }

    suspend fun clear() {
        store.edit { prefs ->
            prefs.clear()
        }
    }
}
