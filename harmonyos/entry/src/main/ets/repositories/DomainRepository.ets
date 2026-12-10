import { HttpClientService } from '../services/HttpClientService';
import { ApiPath } from '../utils/ApiConfig';
import { DomainDTO, DomainPageResult } from '../models/DomainDTO';
import { KnowledgeTopicNode } from '../models/KnowledgeTopicNode';
import { KnowledgePointDetailDTO } from '../models/KnowledgePointDetailDTO';
import { OfflineCacheRepository } from './OfflineCacheRepository';
import { KnowledgePointCache } from '../models/OfflineCacheModels';
import { Logger } from '../utils/Logger';

const MODULE: string = 'DomainRepository';

/**
 * 领域知识 Repository
 * 封装 API-01~API-04 调用 + 离线优先缓存策略
 * 先查 relationalStore 缓存，缓存未命中请求网络，在线查看后写入缓存（MFR-01.4）
 */
export class DomainRepository {
  /**
   * API-01: 领域列表
   * GET /api/v1/domains
   */
  static async getDomains(forceRefresh: boolean = false): Promise<DomainDTO[]> {
    if (!forceRefresh) {
      // TODO: 领域列表缓存（当前直接请求网络）
    }
    const result: DomainPageResult = await HttpClientService.get<DomainPageResult>(ApiPath.DOMAINS, '?page=1&pageSize=100');
    return result.list;
  }

  /**
   * API-02: 领域详情
   * GET /api/v1/domains/{domainId}
   */
  static async getDomain(domainId: string): Promise<DomainDTO> {
    return await HttpClientService.get<DomainDTO>(ApiPath.domain(domainId));
  }

  /**
   * API-03: 领域知识主题树
   * GET /api/v1/domains/{domainId}/topics
   */
  static async getTopicTree(domainId: string): Promise<KnowledgeTopicNode[]> {
    return await HttpClientService.get<KnowledgeTopicNode[]>(ApiPath.domainTopics(domainId));
  }

  /**
   * API-04: 知识点详情
   * GET /api/v1/knowledge-points/{knowledgePointId}
   * 离线优先：先查缓存，缓存未命中请求网络，在线查看后写入缓存
   */
  static async getKnowledgePoint(knowledgePointId: string): Promise<KnowledgePointDetailDTO> {
    // 先查缓存
    const cached: KnowledgePointCache | null = await OfflineCacheRepository.getKnowledgePoint(knowledgePointId);
    if (cached !== null) {
      Logger.info(MODULE, `KnowledgePoint cache hit: ${knowledgePointId}`);
      const detail: KnowledgePointDetailDTO = {
        知识点标识: cached.知识点标识,
        知识点标题: cached.知识点标题,
        所属领域标识: cached.所属领域标识,
        所属领域名称: cached.所属领域名称,
        所属课程标识: cached.所属课程标识,
        知识内容正文: cached.知识内容正文,
        核心概念标签: cached.核心概念标签,
        面包屑路径: cached.面包屑路径,
        关联知识点列表: cached.关联知识点列表
      };
      return detail;
    }

    // 缓存未命中，请求网络
    const detail: KnowledgePointDetailDTO =
      await HttpClientService.get<KnowledgePointDetailDTO>(ApiPath.knowledgePoint(knowledgePointId));

    // 写入缓存（MFR-01.4）
    const cache: KnowledgePointCache = {
      知识点标识: detail.知识点标识,
      知识点标题: detail.知识点标题,
      所属领域标识: detail.所属领域标识,
      所属领域名称: detail.所属领域名称,
      所属课程标识: detail.所属课程标识,
      知识内容正文: detail.知识内容正文,
      核心概念标签: detail.核心概念标签,
      面包屑路径: detail.面包屑路径,
      关联知识点列表: detail.关联知识点列表,
      缓存时间: Date.now(),
      缓存来源: 'online'
    };
    await OfflineCacheRepository.saveKnowledgePoint(cache);

    return detail;
  }
}