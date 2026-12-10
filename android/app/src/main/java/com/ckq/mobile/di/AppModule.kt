package com.ckq.mobile.di

import android.content.Context
import com.ckq.mobile.data.local.AppDatabase
import com.ckq.mobile.data.local.ChapterCacheDao
import com.ckq.mobile.data.local.CourseChapterCacheDao
import com.ckq.mobile.data.local.KnowledgePointCacheDao
import com.ckq.mobile.data.local.ReadingPreferenceDao
import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.data.service.RetryHandler
import com.ckq.mobile.data.service.TokenManager
import com.ckq.mobile.platform.BiometricAuthUtil
import com.ckq.mobile.platform.CryptoUtil
import com.ckq.mobile.platform.DataStoreUtil
import com.ckq.mobile.platform.HttpUtil
import com.ckq.mobile.platform.ImagePickerUtil
import com.ckq.mobile.platform.PushUtil
import com.ckq.mobile.platform.RoomUtil
import com.ckq.mobile.platform.ScreenshotGuardUtil
import com.ckq.mobile.platform.SpeechRecognizerUtil
import com.ckq.mobile.platform.ThemeUtil
import com.ckq.mobile.ui.components.TokenSecureStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 应用级模块：提供 Context、平台层、数据层单例。
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDataStoreUtil(@ApplicationContext context: Context): DataStoreUtil =
        DataStoreUtil(context)

    @Provides
    @Singleton
    fun provideRoomUtil(@ApplicationContext context: Context): RoomUtil = RoomUtil(context)

    @Provides
    @Singleton
    fun provideAppDatabase(roomUtil: RoomUtil): AppDatabase = roomUtil.database

    @Provides
    @Singleton
    fun provideKnowledgePointCacheDao(db: AppDatabase): KnowledgePointCacheDao =
        db.knowledgePointCacheDao()

    @Provides
    @Singleton
    fun provideChapterCacheDao(db: AppDatabase): ChapterCacheDao = db.chapterCacheDao()

    @Provides
    @Singleton
    fun provideCourseChapterCacheDao(db: AppDatabase): CourseChapterCacheDao =
        db.courseChapterCacheDao()

    @Provides
    @Singleton
    fun provideReadingPreferenceDao(db: AppDatabase): ReadingPreferenceDao =
        db.readingPreferenceDao()

    @Provides
    @Singleton
    fun provideCryptoUtil(): CryptoUtil = CryptoUtil()

    @Provides
    @Singleton
    fun provideTokenSecureStore(
        cryptoUtil: CryptoUtil,
        @ApplicationContext context: Context
    ): TokenSecureStore = TokenSecureStore(cryptoUtil, context)

    @Provides
    @Singleton
    fun provideTokenManager(tokenSecureStore: TokenSecureStore): TokenManager =
        TokenManager(tokenSecureStore)

    @Provides
    @Singleton
    fun provideBiometricAuthUtil(@ApplicationContext context: Context): BiometricAuthUtil =
        BiometricAuthUtil(context)

    @Provides
    @Singleton
    fun provideSpeechRecognizerUtil(@ApplicationContext context: Context): SpeechRecognizerUtil =
        SpeechRecognizerUtil(context)

    @Provides
    @Singleton
    fun providePushUtil(): PushUtil = PushUtil()

    @Provides
    @Singleton
    fun provideThemeUtil(dataStoreUtil: DataStoreUtil): ThemeUtil = ThemeUtil(dataStoreUtil)

    @Provides
    @Singleton
    fun provideScreenshotGuardUtil(): ScreenshotGuardUtil = ScreenshotGuardUtil()

    @Provides
    @Singleton
    fun provideImagePickerUtil(@ApplicationContext context: Context): ImagePickerUtil =
        ImagePickerUtil(context)

    @Provides
    @Singleton
    fun provideErrorHandler(): ErrorHandler = ErrorHandler

    @Provides
    @Singleton
    fun provideRetryHandler(): RetryHandler = RetryHandler()
}
