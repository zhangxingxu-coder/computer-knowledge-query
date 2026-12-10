import { HttpClientService } from '../services/HttpClientService';
import { ApiPath } from '../utils/ApiConfig';
import { MajorDTO, MajorPageResult } from '../models/MajorDTO';
import { CourseDTO, CoursePageResult } from '../models/CourseDTO';
import { CourseChapterNode } from '../models/CourseChapterNode';
import { CourseSearchResultDTO, CourseSearchResultPageResult } from '../models/CourseSearchResultDTO';
import { OfflineCacheRepository } from './OfflineCacheRepository';
import { CourseChapterCache } from '../models/OfflineCacheModels';
import { Logger } from '../utils/Logger';

const MODULE: string = 'CourseRepository';

/**
 * 课程 Repository
 * 封装 API-05~API-08 调用 + 离线优先缓存策略
 * 课程章节正文缓存（MFR-02.3）
 */
export class CourseRepository {
  /**
   * API-05: 专业列表
   * GET /api/v1/majors
   */
  static async getMajors(): Promise<MajorDTO[]> {
    const result: MajorPageResult = await HttpClientService.get<MajorPageResult>(ApiPath.MAJORS, '?page=1&pageSize=100');
    return result.list;
  }

  /**
   * API-06: 专业课程列表
   * GET /api/v1/majors/{majorId}/courses
   */
  static async getCourses(majorId: string): Promise<CourseDTO[]> {
    const result: CoursePageResult =
      await HttpClientService.get<CoursePageResult>(ApiPath.majorCourses(majorId), '?page=1&pageSize=100');
    return result.list;
  }

  /**
   * API-07: 课程章节树
   * GET /api/v1/courses/{courseId}
   */
  static async getCourseChapters(courseId: string): Promise<CourseChapterNode[]> {
    return await HttpClientService.get<CourseChapterNode[]>(ApiPath.course(courseId));
  }

  /**
   * API-08: 课程内检索
   * GET /api/v1/courses/{courseId}/search
   */
  static async searchInCourse(courseId: string, keyword: string): Promise<CourseSearchResultDTO[]> {
    const query: string = `?q=${encodeURIComponent(keyword)}&page=1&pageSize=50`;
    const result: CourseSearchResultPageResult =
      await HttpClientService.get<CourseSearchResultPageResult>(ApiPath.courseSearch(courseId), query);
    return result.list;
  }

  /**
   * 缓存课程章节内容（MFR-02.3）
   */
  static async cacheCourseChapter(chapterId: string, courseId: string, node: CourseChapterNode): Promise<void> {
    const cache: CourseChapterCache = {
      章节标识: chapterId,
      课程标识: courseId,
      章节标题: node.章节标题,
      层级: node.层级,
      章节内容: node.章节内容,
      子章节: node.子章节,
      缓存时间: Date.now()
    };
    await OfflineCacheRepository.saveCourseChapter(cache);
    Logger.info(MODULE, `CourseChapter cached: ${chapterId}`);
  }
}