package com.ckq.mobile.data.repository

import com.ckq.mobile.data.service.ApiClient
import com.ckq.mobile.data.service.ErrorHandler
import com.ckq.mobile.model.DomainDTO
import com.ckq.mobile.model.KnowledgePointDetailDTO
import com.ckq.mobile.model.KnowledgeTopicNode
import com.ckq.mobile.utils.Logger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 领域知识 Repository（AND-T-029）
 * 封装 API 调用（GET /api/v1/domains、GET /domains/{id}/topics、GET /knowledge-points/{id}），
 * 含离线缓存。
 * 满足 FR-01.1~FR-01.6、MFR-01.4 离线缓存。
 */
@Singleton
class DomainRepository @Inject constructor(
    private val apiClient: ApiClient,
    private val offlineCacheRepository: OfflineCacheRepository,
    private val errorHandler: ErrorHandler
) {

    /**
     * 获取领域列表（API-01）。
     */
    suspend fun getDomains(): List<DomainDTO> {
        return try {
            val result = apiClient.api.getDomains()
            result.list
        } catch (e: Exception) {
            Logger.error("DomainRepository", "getDomains failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取领域详情（API-02）。
     */
    suspend fun getDomain(domainId: String): DomainDTO {
        return try {
            apiClient.api.getDomain(domainId)
        } catch (e: Exception) {
            Logger.error("DomainRepository", "getDomain failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取领域知识主题树（API-03）。
     */
    suspend fun getTopicTree(domainId: String): List<KnowledgeTopicNode> {
        return try {
            apiClient.api.getTopicTree(domainId)
        } catch (e: Exception) {
            Logger.error("DomainRepository", "getTopicTree failed: ${e.message}")
            throw errorHandler.fromNetworkError(e)
        }
    }

    /**
     * 获取知识点详情（API-04），含离线缓存（MFR-01.4）。
     * 离线优先：先查缓存，缓存未命中再请求网络并写入缓存。
     */
    suspend fun getKnowledgePoint(knowledgePointId: String): KnowledgePointDetailDTO {
        // 先查缓存
        val cached = offlineCacheRepository.getKnowledgePointCache(knowledgePointId)
        if (cached != null) {
            return cached.toDetailDTO()
        }
        return try {
            val detail = apiClient.api.getKnowledgePoint(knowledgePointId)
            // 写入缓存
            offlineCacheRepository.saveKnowledgePointCache(detail.toCache())
            detail
        } catch (e: Exception) {
            Logger.error("DomainRepository", "getKnowledgePoint failed: ${e.message}")
            if (cached != null) return cached.toDetailDTO()
            throw errorHandler.fromNetworkError(e)
        }
    }
}

/**
 * KnowledgePointDetailDTO → KnowledgePointCache 转换。
 */
private fun KnowledgePointDetailDTO.toCache(): com.ckq.mobile.model.KnowledgePointCache {
    val gson = com.google.gson.Gson()
    return com.ckq.mobile.model.KnowledgePointCache(
        知识点标识 = this.知识点标识,
        知识点标题 = this.知识点标题,
        所属领域标识 = this.所属领域标识,
        所属领域名称 = this.所属领域名称,
        所属课程标识 = this.所属课程标识,
        知识内容正文 = this.知识内容正文,
        核心概念标签 = gson.toJson(this.核心概念标签),
        面包屑路径 = gson.toJson(this.面包屑路径),
        关联知识点列表 = gson.toJson(this.关联知识点列表),
        缓存时间 = System.currentTimeMillis(),
        缓存来源 = "online"
    )
}

/**
 * KnowledgePointCache → KnowledgePointDetailDTO 转换。
 */
private fun com.ckq.mobile.model.KnowledgePointCache.toDetailDTO(): KnowledgePointDetailDTO {
    val gson = com.google.gson.Gson()
    val conceptTagsType = object : com.google.gson.reflect.TypeToken<List<String>>() {}.type
    val breadcrumbType = object : com.google.gson.reflect.TypeToken<List<com.ckq.mobile.model.BreadcrumbItem>>() {}.type
    val relatedType = object : com.google.gson.reflect.TypeToken<List<com.ckq.mobile.model.KnowledgePointRefDTO>>() {}.type
    return KnowledgePointDetailDTO(
        知识点标识 = this.知识点标识,
        知识点标题 = this.知识点标题,
        所属领域标识 = this.所属领域标识,
        所属领域名称 = this.所属领域名称,
        所属课程标识 = this.所属课程标识,
        知识内容正文 = this.知识内容正文,
        核心概念标签 = gson.fromJson(this.核心概念标签, conceptTagsType),
        面包屑路径 = gson.fromJson(this.面包屑路径, breadcrumbType),
        关联知识点列表 = gson.fromJson(this.关联知识点列表, relatedType)
    )
}
