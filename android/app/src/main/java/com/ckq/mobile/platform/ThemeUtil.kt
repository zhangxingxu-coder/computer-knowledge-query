package com.ckq.mobile.platform

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 主题工具：深色/浅色模式切换（NFR-04.5 / NFR-06.2）
 * 基于 AppCompat Night Mode + Compose Material3 深色主题。
 */
@Singleton
class ThemeUtil @Inject constructor(
    private val dataStoreUtil: DataStoreUtil
) {
    enum class ThemeMode { SYSTEM, LIGHT, DARK }

    /** 以 Flow 形式暴露当前主题模式，供 Compose 响应式订阅。 */
    fun themeMode(): Flow<ThemeMode> =
        dataStoreUtil.getStringFlow(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
            .map { raw ->
                try { ThemeMode.valueOf(raw) } catch (_: IllegalArgumentException) { ThemeMode.SYSTEM }
            }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStoreUtil.putString(KEY_THEME_MODE, mode.name)
        applyThemeMode(mode)
    }

    fun applyThemeMode(mode: ThemeMode) {
        val nightMode = when (mode) {
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    companion object {
        const val KEY_THEME_MODE = "theme_mode"
    }
}

val CKQColorScheme = lightColorScheme(
    primary = Color(0xFF1A73E8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF041E49),
    secondary = Color(0xFF34A853),
    onSecondary = Color.White,
    tertiary = Color(0xFFFBBC05),
    error = Color(0xFFEA4335),
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF202124),
    surface = Color.White,
    onSurface = Color(0xFF202124),
    surfaceVariant = Color(0xFFE8EAED),
    onSurfaceVariant = Color(0xFF5F6368),
    outline = Color(0xFFDADCE0),
)

val CKQDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF041E49),
    primaryContainer = Color(0xFF1F2A3D),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFF81C995),
    onSecondary = Color(0xFF1F3D2E),
    tertiary = Color(0xFFFDD663),
    error = Color(0xFFF28B82),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF3C4043),
    onSurfaceVariant = Color(0xFF9AA0A6),
    outline = Color(0xFF3C4043),
)

/**
 * 应用主题封装，支持深色模式与系统跟随。
 */
@Composable
fun CKQTheme(
    themeMode: ThemeUtil.ThemeMode,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeUtil.ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeUtil.ThemeMode.LIGHT -> false
        ThemeUtil.ThemeMode.DARK -> true
    }
    val colorScheme = if (darkTheme) CKQDarkColorScheme else CKQColorScheme
    MaterialTheme(colorScheme = colorScheme, content = content)
}
