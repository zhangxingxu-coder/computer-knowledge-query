import { SearchResultItem } from '../models/SearchResultDTO';
import { SearchResultDTO } from '../models/SearchResultDTO';
import { SuggestResult } from '../models/SearchResultDTO';
import { SearchRepository, AdvancedSearchParams } from '../repositories/SearchRepository';
import { AppError } from '../services/ErrorHandler';
import { Logger } from '../utils/Logger';

const MODULE: string = 'SearchViewModel';

/**
 * 搜索 ViewModel
 * @Observed + 状态管理
 */
@Observed
export class SearchViewModel {
  keyword: string = '';
  results: SearchResultItem[] = [];
  total: number = 0;
  highlightKeyword: string = '';
  suggest: SuggestResult | null = null;
  typeFilter: string = '';
  history: string[] = [];
  page: number = 1;
  isLoadingMore: boolean = false;
  isLoading: boolean = false;
  error: string | null = null;

  /**
   * 加载搜索历史
   */
  async loadHistory(): Promise<void> {
    this.history = await SearchRepository.getLocalHistory();
  }

  /**
   * 执行搜索
   */
  async search(keyword: string, type: string = '', page: number = 1): Promise<void> {
    this.keyword = keyword;
    if (page === 1) {
      this.isLoading = true;
      this.results = [];
      this.page = 1;
    } else {
      this.isLoadingMore = true;
    }
    this.error = null;
    try {
      const dto: SearchResultDTO = await SearchRepository.search(keyword, type, page, 10);
      if (page === 1) {
        this.results = dto.list;
      } else {
        this.results = this.results.concat(dto.list);
      }
      this.total = dto.total;
      this.highlightKeyword = dto.高亮关键词;
      this.suggest = dto.suggest;
      this.page = page;
      // 记录搜索历史
      if (page === 1) {
        await SearchRepository.recordSearchHistory(keyword);
        await this.loadHistory();
      }
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `search failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
      this.isLoadingMore = false;
    }
  }

  /**
   * 加载更多（懒加载 MFR-04.4）
   */
  async loadMore(): Promise<void> {
    if (this.isLoadingMore || this.results.length >= this.total) {
      return;
    }
    await this.search(this.keyword, this.typeFilter, this.page + 1);
  }

  /**
   * 高级检索
   */
  async advancedSearch(params: AdvancedSearchParams): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      const dto: SearchResultDTO = await SearchRepository.advancedSearch(params);
      this.results = dto.list;
      this.total = dto.total;
      this.highlightKeyword = dto.高亮关键词;
      this.suggest = dto.suggest;
      this.keyword = params.keyword;
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `advancedSearch failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 删除单条历史（MFR-04.2）
   */
  async deleteHistory(keyword: string): Promise<void> {
    await SearchRepository.deleteHistory(keyword);
    await this.loadHistory();
  }

  /**
   * 清空历史（MFR-04.2）
   */
  async clearHistory(): Promise<void> {
    await SearchRepository.clearHistory();
    this.history = [];
  }

  /**
   * 设置类型筛选（FR-04.3）
   */
  setTypeFilter(type: string): void {
    this.typeFilter = type;
  }
}