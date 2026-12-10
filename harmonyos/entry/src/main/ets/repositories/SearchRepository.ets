import { HttpClientService } from '../services/HttpClientService';
import { ApiPath } from '../utils/ApiConfig';
import { SearchResultDTO, SearchResultItem } from '../models/SearchResultDTO';
import { SearchHistoryListDTO, SearchHistoryDTO } from '../models/SearchHistoryDTO';
import { PreferencesUtil } from '../platform/PreferencesUtil';
import { Logger } from '../utils/Logger';

const MODULE: string = 'SearchRepository';
const KEY_HISTORY: string = 'search_history_local';
const MAX_HISTORY: number = 10;

/**
 * 搜索 Repository
 * 封装 API-14~API-16 调用 + 搜索历史本地去重截断 10 条（FR-04.8）
 */
export class SearchRepository {
  /**
   * API-14: 全文搜索
   * GET /api/v1/search?q=关键词&type=类型&page=页码&pageSize=每页
   */
  static async search(keyword: string, type: string = '', page: number = 1, pageSize: number = 10): Promise<SearchResultDTO> {
    let query: string = `?q=${encodeURIComponent(keyword)}&page=${page}&pageSize=${pageSize}`;
    if (type.length > 0) {
      query += `&type=${type}`;
    }
    return await HttpClientService.get<SearchResultDTO>(ApiPath.SEARCH, query);
  }

  /**
   * API-15: 高级检索
   * GET /api/v1/search/advanced?domainId=&courseId=&bookId=&type=&q=&page=&pageSize=
   */
  static async advancedSearch(params: AdvancedSearchParams): Promise<SearchResultDTO> {
    let query: string = `?q=${encodeURIComponent(params.keyword)}&page=${params.page}&pageSize=${params.pageSize}`;
    if (params.domainId.length > 0) {
      query += `&domainId=${params.domainId}`;
    }
    if (params.courseId.length > 0) {
      query += `&courseId=${params.courseId}`;
    }
    if (params.bookId.length > 0) {
      query += `&bookId=${params.bookId}`;
    }
    if (params.type.length > 0) {
      query += `&type=${params.type}`;
    }
    return await HttpClientService.get<SearchResultDTO>(ApiPath.SEARCH_ADVANCED, query);
  }

  /**
   * API-16: 搜索历史
   * GET /api/v1/search/history
   */
  static async getSearchHistory(): Promise<SearchHistoryDTO[]> {
    try {
      const result: SearchHistoryListDTO = await HttpClientService.get<SearchHistoryListDTO>(ApiPath.SEARCH_HISTORY);
      return result.list;
    } catch (err) {
      // 未登录返回空
      Logger.warn(MODULE, `Search history not available: ${(err as Error).message}`);
      return [];
    }
  }

  /**
   * 记录搜索历史到本地（去重，截断 10 条，FR-04.8）
   */
  static async recordSearchHistory(keyword: string): Promise<void> {
    if (keyword.length === 0) {
      return;
    }
    const stored: string = await PreferencesUtil.getString(KEY_HISTORY, '');
    let history: string[] = stored.length > 0 ? JSON.parse(stored) as string[] : [];
    // 去重：移除已存在的相同关键词
    history = history.filter((item: string) => item !== keyword);
    // 添加到头部
    history.unshift(keyword);
    // 截断至 10 条
    if (history.length > MAX_HISTORY) {
      history = history.slice(0, MAX_HISTORY);
    }
    await PreferencesUtil.putString(KEY_HISTORY, JSON.stringify(history));
  }

  /**
   * 获取本地搜索历史
   */
  static async getLocalHistory(): Promise<string[]> {
    const stored: string = await PreferencesUtil.getString(KEY_HISTORY, '');
    if (stored.length === 0) {
      return [];
    }
    try {
      return JSON.parse(stored) as string[];
    } catch (e) {
      return [];
    }
  }

  /**
   * 删除单条搜索历史（MFR-04.2）
   */
  static async deleteHistory(keyword: string): Promise<void> {
    const stored: string = await PreferencesUtil.getString(KEY_HISTORY, '');
    if (stored.length === 0) {
      return;
    }
    let history: string[] = JSON.parse(stored) as string[];
    history = history.filter((item: string) => item !== keyword);
    await PreferencesUtil.putString(KEY_HISTORY, JSON.stringify(history));
  }

  /**
   * 清空全部搜索历史（MFR-04.2）
   */
  static async clearHistory(): Promise<void> {
    await PreferencesUtil.remove(KEY_HISTORY);
  }
}

/**
 * 高级检索参数
 */
export interface AdvancedSearchParams {
  keyword: string;
  domainId: string;
  courseId: string;
  bookId: string;
  type: string;
  page: number;
  pageSize: number;
}