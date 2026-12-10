import { HttpClientService } from '../services/HttpClientService';
import { ApiPath } from '../utils/ApiConfig';
import { BookDTO, BookPageResult } from '../models/BookDTO';
import { BookDetailDTO } from '../models/BookDetailDTO';
import { ChapterContentDTO } from '../models/ChapterContentDTO';
import { ReadingProgressDTO, ReadingProgressUpdateRequest, ReadingProgressUpdateResponse } from '../models/ReadingProgressDTO';
import { OfflineCacheRepository } from './OfflineCacheRepository';
import { ChapterCache } from '../models/OfflineCacheModels';
import { Logger } from '../utils/Logger';

const MODULE: string = 'BookRepository';

/**
 * 著作 Repository
 * 封装 API-09~API-13 调用 + 离线优先缓存策略
 * 章节正文缓存（MFR-03.6），进度同步（MFR-03.2）
 */
export class BookRepository {
  /**
   * API-09: 著作列表
   * GET /api/v1/books
   */
  static async getBooks(domainId: string = ''): Promise<BookDTO[]> {
    const query: string = domainId.length > 0 ? `?domainId=${domainId}&page=1&pageSize=100` : '?page=1&pageSize=100';
    const result: BookPageResult = await HttpClientService.get<BookPageResult>(ApiPath.BOOKS, query);
    return result.list;
  }

  /**
   * API-10: 著作信息
   * GET /api/v1/books/{bookId}
   */
  static async getBookDetail(bookId: string): Promise<BookDetailDTO> {
    return await HttpClientService.get<BookDetailDTO>(ApiPath.book(bookId));
  }

  /**
   * API-11: 章节内容
   * GET /api/v1/books/{bookId}/chapters/{chapterId}?q=高亮关键词
   * 离线优先：先查缓存，缓存未命中请求网络，在线查看后写入缓存
   */
  static async getChapterContent(bookId: string, chapterId: string, keyword: string = ''): Promise<ChapterContentDTO> {
    // 先查缓存
    const cached: ChapterCache | null = await OfflineCacheRepository.getChapter(chapterId);
    if (cached !== null) {
      Logger.info(MODULE, `Chapter cache hit: ${chapterId}`);
      const dto: ChapterContentDTO = {
        章节标识: cached.章节标识,
        bookId: cached.著作标识,
        章节标题: cached.章节标题,
        正文HTML: cached.正文HTML,
        高亮片段: cached.高亮片段,
        面包屑: cached.面包屑
      };
      return dto;
    }

    // 缓存未命中，请求网络
    const query: string = keyword.length > 0 ? `?q=${encodeURIComponent(keyword)}` : '';
    const dto: ChapterContentDTO =
      await HttpClientService.get<ChapterContentDTO>(ApiPath.bookChapter(bookId, chapterId), query, true);

    // 写入缓存（MFR-03.6）
    const cache: ChapterCache = {
      章节标识: dto.章节标识,
      著作标识: bookId,
      章节标题: dto.章节标题,
      正文HTML: dto.正文HTML,
      高亮片段: dto.高亮片段,
      面包屑: dto.面包屑,
      缓存时间: Date.now(),
      缓存来源: 'online'
    };
    await OfflineCacheRepository.saveChapter(cache);

    return dto;
  }

  /**
   * API-12: 阅读进度查询
   * GET /api/v1/reading-progress/{bookId}
   * 需登录
   */
  static async getReadingProgress(bookId: string): Promise<ReadingProgressDTO> {
    return await HttpClientService.get<ReadingProgressDTO>(ApiPath.readingProgress(bookId), '', true);
  }

  /**
   * API-13: 阅读进度更新
   * PUT /api/v1/reading-progress/{bookId}
   * 需登录
   */
  static async updateReadingProgress(bookId: string, lastChapterId: string): Promise<ReadingProgressUpdateResponse> {
    const request: ReadingProgressUpdateRequest = { lastChapterId: lastChapterId };
    return await HttpClientService.put<ReadingProgressUpdateResponse>(
      ApiPath.readingProgress(bookId), request, true);
  }
}