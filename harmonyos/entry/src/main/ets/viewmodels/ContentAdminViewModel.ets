import { KnowledgePointCreateDTO, KnowledgePointUpdateDTO } from '../models/KnowledgePointCreateDTO';
import { BookCreateDTO } from '../models/BookCreateDTO';
import { AuditLog } from '../models/AuditLog';
import { ContentAdminRepository } from '../repositories/ContentAdminRepository';
import { AppError } from '../services/ErrorHandler';
import { Logger } from '../utils/Logger';

const MODULE: string = 'ContentAdminViewModel';

/**
 * 内容管理 ViewModel
 * @Observed + 状态管理
 * FR-06.1/2/3/4 知识点录入/编辑/上下架/字段校验
 */
@Observed
export class ContentAdminViewModel {
  kpForm: KnowledgePointCreateDTO = {
    title: '',
    domainId: '',
    courseId: null,
    topicId: null,
    content: '',
    conceptTags: [],
    relatedKnowledgePointIds: [],
    status: '上架'
  };
  bookForm: BookCreateDTO = {
    title: '',
    author: '',
    summary: '',
    domainId: '',
    coverImageId: null,
    status: '上架'
  };
  validationErrors: string[] = [];
  contentList: AuditLog[] = [];
  auditLogs: AuditLog[] = [];
  screenshotGuardEnabled: boolean = false;
  isLoading: boolean = false;
  error: string | null = null;
  success: string | null = null;

  /**
   * 创建知识点（FR-06.1/4）
   */
  async createKnowledgePoint(): Promise<void> {
    // 字段校验（FR-06.4）
    this.validationErrors = ContentAdminRepository.validateKnowledgePoint(this.kpForm);
    if (this.validationErrors.length > 0) {
      this.error = '请补全必填字段';
      return;
    }
    this.isLoading = true;
    this.error = null;
    this.success = null;
    try {
      await ContentAdminRepository.createKnowledgePoint(this.kpForm);
      this.success = '知识点保存成功';
      // 重置表单
      this.kpForm = {
        title: '',
        domainId: '',
        courseId: null,
        topicId: null,
        content: '',
        conceptTags: [],
        relatedKnowledgePointIds: [],
        status: '上架'
      };
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `createKnowledgePoint failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 编辑知识点（FR-06.2）
   */
  async updateKnowledgePoint(knowledgePointId: string): Promise<void> {
    this.validationErrors = ContentAdminRepository.validateKnowledgePoint(this.kpForm);
    if (this.validationErrors.length > 0) {
      this.error = '请补全必填字段';
      return;
    }
    this.isLoading = true;
    this.error = null;
    this.success = null;
    try {
      const dto: KnowledgePointUpdateDTO = {
        title: this.kpForm.title,
        domainId: this.kpForm.domainId,
        courseId: this.kpForm.courseId,
        topicId: this.kpForm.topicId,
        content: this.kpForm.content,
        conceptTags: this.kpForm.conceptTags,
        relatedKnowledgePointIds: this.kpForm.relatedKnowledgePointIds,
        status: this.kpForm.status
      };
      await ContentAdminRepository.updateKnowledgePoint(knowledgePointId, dto);
      this.success = '知识点更新成功';
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `updateKnowledgePoint failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 知识点上下架（MFR-06.5）
   */
  async toggleKnowledgePointStatus(knowledgePointId: string, status: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      await ContentAdminRepository.toggleKnowledgePointStatus(knowledgePointId, status);
      this.success = `知识点已${status}`;
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `toggleKnowledgePointStatus failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 著作录入
   */
  async createBook(): Promise<void> {
    this.validationErrors = [];
    if (this.bookForm.title.length === 0) {
      this.validationErrors.push('标题');
    }
    if (this.validationErrors.length > 0) {
      this.error = '请补全必填字段';
      return;
    }
    this.isLoading = true;
    this.error = null;
    this.success = null;
    try {
      await ContentAdminRepository.createBook(this.bookForm);
      this.success = '著作保存成功';
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `createBook failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 著作上下架（MFR-06.5）
   */
  async toggleBookStatus(bookId: string, status: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      await ContentAdminRepository.toggleBookStatus(bookId, status);
      this.success = `著作已${status}`;
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `toggleBookStatus failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 加载审计日志（NFR-03.4）
   */
  async loadAuditLogs(): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.auditLogs = await ContentAdminRepository.getAuditLogs();
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `loadAuditLogs failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 设置截图保护状态（MFR-06.4）
   */
  setScreenshotGuard(enabled: boolean): void {
    this.screenshotGuardEnabled = enabled;
  }

  /**
   * 更新表单字段
   */
  updateFormField(field: string, value: string): void {
    // ArkTS 不支持动态属性名，逐字段处理
    switch (field) {
      case 'title':
        this.kpForm = {
          title: value,
          domainId: this.kpForm.domainId,
          courseId: this.kpForm.courseId,
          topicId: this.kpForm.topicId,
          content: this.kpForm.content,
          conceptTags: this.kpForm.conceptTags,
          relatedKnowledgePointIds: this.kpForm.relatedKnowledgePointIds,
          status: this.kpForm.status
        };
        break;
      case 'domainId':
        this.kpForm = {
          title: this.kpForm.title,
          domainId: value,
          courseId: this.kpForm.courseId,
          topicId: this.kpForm.topicId,
          content: this.kpForm.content,
          conceptTags: this.kpForm.conceptTags,
          relatedKnowledgePointIds: this.kpForm.relatedKnowledgePointIds,
          status: this.kpForm.status
        };
        break;
      case 'content':
        this.kpForm = {
          title: this.kpForm.title,
          domainId: this.kpForm.domainId,
          courseId: this.kpForm.courseId,
          topicId: this.kpForm.topicId,
          content: value,
          conceptTags: this.kpForm.conceptTags,
          relatedKnowledgePointIds: this.kpForm.relatedKnowledgePointIds,
          status: this.kpForm.status
        };
        break;
      case 'status':
        this.kpForm = {
          title: this.kpForm.title,
          domainId: this.kpForm.domainId,
          courseId: this.kpForm.courseId,
          topicId: this.kpForm.topicId,
          content: this.kpForm.content,
          conceptTags: this.kpForm.conceptTags,
          relatedKnowledgePointIds: this.kpForm.relatedKnowledgePointIds,
          status: value
        };
        break;
      default:
        break;
    }
  }
}