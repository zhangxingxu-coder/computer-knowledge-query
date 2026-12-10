package com.ckq.mobile.di

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.RetryHandler
import com.ckq.mobile.data.service.TokenManager
import com.ckq.mobile.platform.HttpUtil
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 网络模块：提供 HttpUtil、ApiClient。
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpUtil(retryHandler: RetryHandler, tokenManager: TokenManager): HttpUtil =
        HttpUtil(retryHandler, tokenManager)

    @Provides
    @Singleton
    fun provideApiClient(httpUtil: HttpUtil): ApiClient = ApiClient(httpUtil)
}
