import { MajorDTO } from '../models/MajorDTO';
import { CourseDTO } from '../models/CourseDTO';
import { CourseChapterNode } from '../models/CourseChapterNode';
import { CourseSearchResultDTO } from '../models/CourseSearchResultDTO';
import { CourseRepository } from '../repositories/CourseRepository';
import { AppError } from '../services/ErrorHandler';
import { Logger } from '../utils/Logger';

const MODULE: string = 'CourseViewModel';

/**
 * 课程 ViewModel
 * @Observed + 状态管理
 */
@Observed
export class CourseViewModel {
  majorList: MajorDTO[] = [];
  courseList: CourseDTO[] = [];
  chapterTree: CourseChapterNode[] = [];
  expandedChapters: Set<string> = new Set<string>();
  searchResults: CourseSearchResultDTO[] = [];
  isLoading: boolean = false;
  error: string | null = null;

  /**
   * 加载专业列表
   */
  async loadMajors(): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.majorList = await CourseRepository.getMajors();
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `loadMajors failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 加载课程列表
   */
  async loadCourses(majorId: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.courseList = await CourseRepository.getCourses(majorId);
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `loadCourses failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 加载课程章节树
   */
  async loadChapters(courseId: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.chapterTree = await CourseRepository.getCourseChapters(courseId);
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `loadChapters failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 课程内检索
   */
  async searchInCourse(courseId: string, keyword: string): Promise<void> {
    this.isLoading = true;
    this.error = null;
    try {
      this.searchResults = await CourseRepository.searchInCourse(courseId, keyword);
    } catch (err) {
      const appError: AppError = err as AppError;
      this.error = appError.message;
      Logger.error(MODULE, `searchInCourse failed: ${appError.message}`);
    } finally {
      this.isLoading = false;
    }
  }

  /**
   * 切换章节展开/折叠（MFR-02.2）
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