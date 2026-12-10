package com.ckq.mobile.di

import com.ckq.mobile.data.repository.AuthRepository
import com.ckq.mobile.data.repository.BookRepository
import com.ckq.mobile.data.repository.ContentAdminRepository
import com.ckq.mobile.data.repository.CourseRepository
import com.ckq.mobile.data.repository.DomainRepository
import com.ckq.mobile.data.repository.OfflineCacheRepository
import com.ckq.mobile.data.repository.SearchRepository
import com.ckq.mobile.data.repository.UserManagerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository 模块：绑定全部 8 个 Repository 实现。
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideDomainRepository(impl: DomainRepository): DomainRepository = impl

    @Provides
    @Singleton
    fun provideCourseRepository(impl: CourseRepository): CourseRepository = impl

    @Provides
    @Singleton
    fun provideBookRepository(impl: BookRepository): BookRepository = impl

    @Provides
    @Singleton
    fun provideSearchRepository(impl: SearchRepository): SearchRepository = impl

    @Provides
    @Singleton
    fun provideAuthRepository(impl: AuthRepository): AuthRepository = impl

    @Provides
    @Singleton
    fun provideContentAdminRepository(impl: ContentAdminRepository): ContentAdminRepository = impl

    @Provides
    @Singleton
    fun provideUserManagerRepository(impl: UserManagerRepository): UserManagerRepository = impl

    @Provides
    @Singleton
    fun provideOfflineCacheRepository(impl: OfflineCacheRepository): OfflineCacheRepository = impl
}
