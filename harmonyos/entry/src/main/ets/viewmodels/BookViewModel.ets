import { BookDTO } from '../models/BookDTO';
import { BookDetailDTO } from '../models/BookDetailDTO';
import { ChapterContentDTO } from '../models/ChapterContentDTO';
import { ReadingProgressDTO } from '../models/ReadingProgressDTO';
import { BookRepository } from '../repositories/BookRepository';
import { OfflineCacheRepository } from '../repositories/OfflineCacheRepository';
import { ReadingPreference } from '../models/OfflineCacheModels';
import { FontSizeLevel, ReadingOrientation, CacheSource } from '../models/OfflineCacheModels';
import { AppError, ErrorType } from '../services/ErrorHandler';
import { PreferencesUtil } from '../platform/PreferencesUtil';
import { Logger } from '../utils/Logger';

const MODULE: string = 'BookViewModel';

/**
 * 著作 ViewModel
 * @Observed + 状态管理
 * MFR-03.5 阅读偏好持久化
 */
@Observed
export class BookViewModel {
  bookList: BookDTO[] = [];
  bookDetail: BookDetailDTO | null = null;
  chapterContent: ChapterContentDTO | null = null;
  fontSizeLevel: string = FontSizeLevel.MEDIUM;
  orientation: string = ReadingOrientation.PORTRAIT;
  readingProgress: ReadingProgressDTO | null = null;
  expandedChapters: Set<string> = new Set<string>();
  isLoading: boolean = false;
  error: string | null = null;

  private static readonly KEY_FONT_SIZE: string = 'reading_font_size';
  private static readonly KEY_ORIENTATION: string = 'reading_orientation';
  private static readonly KEY_LAST_BOOK: string = 'reading_last_book';
  private static readonly KEY_LAST_CHAPTER: string = 'reading_last_chapter';

  /**
   * 初始化阅读偏好（MFR-03.5）
   */
  async initPreferences(): Promise<void> {
    this.fontSizeLevel = await PreferencesUtil.getString(BookViewModel.KEY_FONT_SIZE, FontSizeLevel.MEDIUM);
    this.orientation = await PreferencesUtil.getString(BookViewModel.KEY_ORIENTATION, ReadingOrientation.PORTRAIT);
    // 从本地缓存读取最后阅读位置
    const pref: ReadingPreference | null = await OfflineCacheRepository.getReadingPreference();
    if (pref !== null) {
      this.readingProgress = {
        记录标识: '',
        用户标识: '',
        著作标识: pref.最后著作标识 !== null ? pref.最后著作标识 : '',
        最后章节标识: pref.最后章节标识 !== null ? pref.最后章节标识 : '',
        更新时间: new Date(pref.更新时间).toString()
      };
    }
  }

  /**
   * 加载著作列表
   */
  async loadBooks(domainId: string = ''): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.bookList = await BookRepository.getBooks(domainId);
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `loadBooks failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 加载著作详情
   */
  async loadBookDetail(bookId: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.bookDetail = await BookRepository.getBookDetail(bookId);
    } catch (err) {
      const appError: AppError = err as AppError;
      if (appError.type === ErrorType.NOT_FOUND) {
        this.error = '著作不存在';
      } else {
        this.error = appError.message;
      }
      Logger.error(MODULE, `loadBookDetail failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 加载章节内容
   */
  async loadChapterContent(bookId: string, chapterId: string, keyword: string = ''): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.chapterContent = await BookRepository.getChapterContent(bookId, chapterId, keyword);
    } catch (err) {
      const appError: AppError = err as AppError;
      if (appError.type === ErrorType.NOT_FOUND) {
        this.error = '章节不存在';
      } else {
        this.error = appError.message;
      }
      Logger.error(MODULE, `loadChapterContent failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 加载阅读进度（API-12，需登录）
   */
  async loadReadingProgress(bookId: string): Promise<void> {
    try {
      this.readingProgress = await BookRepository.getReadingProgress(bookId);
    } catch (err) {
      // 未登录或无进度，不报错
      Logger.info(MODULE, `Reading progress not available: ${(err as Error).message}`);
    }
  }

  /**
   * 更新阅读进度（API-13，MFR-03.2）
   */
  async updateReadingProgress(bookId: string, chapterId: string): Promise<void> {
    try {
      await BookRepository.updateReadingProgress(bookId, chapterId);
      // 同时持久化到本地（MFR-03.5）
      const pref: ReadingPreference = {
        字号档位: this.fontSizeLevel,
        阅读方向: this.orientation,
        最后著作标识: bookId,
        最后章节标识: chapterId,
        更新时间: Date.now()
      };
      await OfflineCacheRepository.saveReadingPreference(pref);
      await PreferencesUtil.putString(BookViewModel.KEY_LAST_BOOK, bookId);
      await PreferencesUtil.putString(BookViewModel.KEY_LAST_CHAPTER, chapterId);
    } catch (err) {
      Logger.warn(MODULE, `updateReadingProgress failed: ${(err as Error).message}`);
    }
  }

  /**
   * 设置字号档位（MFR-03.3/5）
   */
  async setFontSizeLevel(level: string): Promise<void> {
    this.fontSizeLevel = level;
    await PreferencesUtil.putString(BookViewModel.KEY_FONT_SIZE, level);
  }

  /**
   * 设置阅读方向（MFR-03.4/5）
   */
  async setOrientation(orientation: string): Promise<void> {
    this.orientation = orientation;
    await PreferencesUtil.putString(BookViewModel.KEY_ORIENTATION, orientation);
  }

  /**
   * 切换目录章节展开/折叠
   */
  toggleChapter(chapterId: string): void {
    const newSet: Set<string> = new Set<string>(this.expandedChapters);
    if (newSet.has(chapterId)) {
      newSet.delete(chapterId);
    } else {
      newSet.add(chapterId);
    }
    this.expandedChapters = newSet;
  }
}