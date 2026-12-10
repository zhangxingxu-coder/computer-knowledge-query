import { DomainDTO } from '../models/DomainDTO';
import { KnowledgeTopicNode } from '../models/KnowledgeTopicNode';
import { KnowledgePointDetailDTO } from '../models/KnowledgePointDetailDTO';
import { KnowledgePointRefDTO } from '../models/KnowledgePointRefDTO';
import { DomainRepository } from '../repositories/DomainRepository';
import { AppError, ErrorType } from '../services/ErrorHandler';
import { Logger } from '../utils/Logger';

const MODULE: string = 'DomainViewModel';

/**
 * 领域知识 ViewModel
 * @Observed + 状态管理
 * 编排 Repository 调用，处理业务规则
 */
@Observed
export class DomainViewModel {
  domainList: DomainDTO[] = [];
  expandedTopics: Set<string> = new Set<string>();
  knowledgePoint: KnowledgePointDetailDTO | null = null;
  relatedPoints: KnowledgePointRefDTO[] = [];
  isLoading: boolean = false;
  error: string | null = null;

  private repo: DomainRepository = new DomainRepository();

  /**
   * 加载领域列表
   */
  async loadDomains(forceRefresh: boolean = false): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.domainList = await DomainRepository.getDomains(forceRefresh);
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `loadDomains failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 加载主题树
   */
  async loadTopicTree(domainId: string): Promise<KnowledgeTopicNode[]> {
    this.isLoading = true;
    this.error = null;
    try {
      return await DomainRepository.getTopicTree(domainId);
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `loadTopicTree failed: ${appError.message}`);
      return [];
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 加载知识点详情
   */
  async loadKnowledgePoint(knowledgePointId: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      const detail: KnowledgePointDetailDTO = await DomainRepository.getKnowledgePoint(knowledgePointId);
      this.knowledgePoint = detail;
      this.relatedPoints = detail.关联知识点列表;
    } catch (err) {
      const appError: AppError = err as AppError;
      if (appError.type === ErrorType.NOT_FOUND) {
        this.error = '知识点不存在';
      } else {
        this.error = appError.message;
      }
      Logger.error(MODULE, `loadKnowledgePoint failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 切换主题展开/折叠状态（MFR-01.2）
   */
  toggleTopic(topicId: string): void {
    const newSet: Set<string> = new Set<string>(this.expandedTopics);
    if (newSet.has(topicId)) {
      newSet.delete(topicId);
    } else {
      newSet.add(topicId);
    }
    this.expandedTopics = newSet;
  }
}