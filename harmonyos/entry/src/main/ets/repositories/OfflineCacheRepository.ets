import { relationalStore } from '@kit.ArkData';
import { RelationalStoreUtil } from '../platform/RelationalStoreUtil';
import { KnowledgePointCache, ChapterCache, CourseChapterCache, ReadingPreference } from '../models/OfflineCacheModels';
import { CacheSource } from '../models/OfflineCacheModels';
import { BreadcrumbItem } from '../models/BreadcrumbItem';
import { KnowledgePointRefDTO } from '../models/KnowledgePointRefDTO';
import { CourseChapterNode } from '../models/CourseChapterNode';
import { Logger } from '../utils/Logger';

const MODULE: string = 'OfflineCacheRepository';
const TABLE_KP: string = 'knowledge_point_cache';
const TABLE_CHAPTER: string = 'chapter_cache';
const TABLE_COURSE_CHAPTER: string = 'course_chapter_cache';
const TABLE_READING_PREF: string = 'reading_preference';
const LRU_KEEP_COUNT: number = 200;

/**
 * 离线缓存 Repository
 * 封装 relationalStore 缓存读写，LRU 淘汰
 * 供 Domain/Course/Book Repository 共用
 * MFR-01.4/02.3/03.6 离线缓存
 */
export class OfflineCacheRepository {
  // ===== 知识点缓存 =====

  static async saveKnowledgePoint(cache: KnowledgePointCache): Promise<void> {
    const values: relationalStore.ValuesBucket = {
      '知识点标识': cache.知识点标识,
      '知识点标题': cache.知识点标题,
      '所属领域标识': cache.所属领域标识,
      '所属领域名称': cache.所属领域名称,
      '所属课程标识': cache.所属课程标识,
      '知识内容正文': cache.知识内容正文,
      '核心概念标签': JSON.stringify(cache.核心概念标签),
      '面包屑路径': JSON.stringify(cache.面包屑路径),
      '关联知识点列表': JSON.stringify(cache.关联知识点列表),
      '缓存时间': cache.缓存时间,
      '缓存来源': CacheSource.ONLINE
    };
    await RelationalStoreUtil.insert(TABLE_KP, values);
    await RelationalStoreUtil.lruEvict(TABLE_KP, '缓存时间', LRU_KEEP_COUNT);
    Logger.info(MODULE, `KnowledgePoint cached: ${cache.知识点标识}`);
  }

  static async getKnowledgePoint(knowledgePointId: string): Promise<KnowledgePointCache | null> {
    const predicates: relationalStore.RdbPredicates = new relationalStore.RdbPredicates(TABLE_KP);
    predicates.equalTo('知识点标识', knowledgePointId);
    const resultSet: relationalStore.ResultSet = await RelationalStoreUtil.query(TABLE_KP, predicates);
    try {
      if (resultSet.goToFirstRow()) {
        const cache: KnowledgePointCache = {
          知识点标识: resultSet.getString(resultSet.getColumnIndex('知识点标识')),
          知识点标题: resultSet.getString(resultSet.getColumnIndex('知识点标题')),
          所属领域标识: resultSet.getString(resultSet.getColumnIndex('所属领域标识')),
          所属领域名称: resultSet.getString(resultSet.getColumnIndex('所属领域名称')),
          所属课程标识: resultSet.getString(resultSet.getColumnIndex('所属课程标识')),
          知识内容正文: resultSet.getString(resultSet.getColumnIndex('知识内容正文')),
          核心概念标签: JsonParseStringArray(resultSet.getString(resultSet.getColumnIndex('核心概念标签'))),
          面包屑路径: JsonParseBreadcrumbList(resultSet.getString(resultSet.getColumnIndex('面包屑路径'))),
          关联知识点列表: JsonParseKpRefList(resultSet.getString(resultSet.getColumnIndex('关联知识点列表'))),
          缓存时间: resultSet.getLong(resultSet.getColumnIndex('缓存时间')),
          缓存来源: resultSet.getString(resultSet.getColumnIndex('缓存来源'))
        };
        return cache;
      }
      return null;
    } finally {
      resultSet.close();
    }
  }

  // ===== 章节缓存 =====

  static async saveChapter(cache: ChapterCache): Promise<void> {
    const values: relationalStore.ValuesBucket = {
      '章节标识': cache.章节标识,
      '著作标识': cache.著作标识,
      '章节标题': cache.章节标题,
      '正文HTML': cache.正文HTML,
      '高亮片段': JSON.stringify(cache.高亮片段),
      '面包屑': JSON.stringify(cache.面包屑),
      '缓存时间': cache.缓存时间,
      '缓存来源': CacheSource.ONLINE
    };
    await RelationalStoreUtil.insert(TABLE_CHAPTER, values);
    await RelationalStoreUtil.lruEvict(TABLE_CHAPTER, '缓存时间', LRU_KEEP_COUNT);
    Logger.info(MODULE, `Chapter cached: ${cache.章节标识}`);
  }

  static async getChapter(chapterId: string): Promise<ChapterCache | null> {
    const predicates: relationalStore.RdbPredicates = new relationalStore.RdbPredicates(TABLE_CHAPTER);
    predicates.equalTo('章节标识', chapterId);
    const resultSet: relationalStore.ResultSet = await RelationalStoreUtil.query(TABLE_CHAPTER, predicates);
    try {
      if (resultSet.goToFirstRow()) {
        const cache: ChapterCache = {
          章节标识: resultSet.getString(resultSet.getColumnIndex('章节标识')),
          著作标识: resultSet.getString(resultSet.getColumnIndex('著作标识')),
          章节标题: resultSet.getString(resultSet.getColumnIndex('章节标题')),
          正文HTML: resultSet.getString(resultSet.getColumnIndex('正文HTML')),
          高亮片段: JsonParseStringArray(resultSet.getString(resultSet.getColumnIndex('高亮片段'))),
          面包屑: JsonParseBreadcrumbList(resultSet.getString(resultSet.getColumnIndex('面包屑'))),
          缓存时间: resultSet.getLong(resultSet.getColumnIndex('缓存时间')),
          缓存来源: resultSet.getString(resultSet.getColumnIndex('缓存来源'))
        };
        return cache;
      }
      return null;
    } finally {
      resultSet.close();
    }
  }

  // ===== 课程章节缓存 =====

  static async saveCourseChapter(cache: CourseChapterCache): Promise<void> {
    const values: relationalStore.ValuesBucket = {
      '章节标识': cache.章节标识,
      '课程标识': cache.课程标识,
      '章节标题': cache.章节标题,
      '层级': cache.层级,
      '章节内容': cache.章节内容,
      '子章节': JSON.stringify(cache.子章节),
      '缓存时间': cache.缓存时间
    };
    await RelationalStoreUtil.insert(TABLE_COURSE_CHAPTER, values);
    Logger.info(MODULE, `CourseChapter cached: ${cache.章节标识}`);
  }

  static async getCourseChapter(chapterId: string): Promise<CourseChapterCache | null> {
    const predicates: relationalStore.RdbPredicates = new relationalStore.RdbPredicates(TABLE_COURSE_CHAPTER);
    predicates.equalTo('章节标识', chapterId);
    const resultSet: relationalStore.ResultSet = await RelationalStoreUtil.query(TABLE_COURSE_CHAPTER, predicates);
    try {
      if (resultSet.goToFirstRow()) {
        const cache: CourseChapterCache = {
          章节标识: resultSet.getString(resultSet.getColumnIndex('章节标识')),
          课程标识: resultSet.getString(resultSet.getColumnIndex('课程标识')),
          章节标题: resultSet.getString(resultSet.getColumnIndex('章节标题')),
          层级: resultSet.getLong(resultSet.getColumnIndex('层级')),
          章节内容: resultSet.getString(resultSet.getColumnIndex('章节内容')),
          子章节: JsonParseCourseChapterList(resultSet.getString(resultSet.getColumnIndex('子章节'))),
          缓存时间: resultSet.getLong(resultSet.getColumnIndex('缓存时间'))
        };
        return cache;
      }
      return null;
    } finally {
      resultSet.close();
    }
  }

  // ===== 阅读偏好 =====

  static async saveReadingPreference(pref: ReadingPreference): Promise<void> {
    const values: relationalStore.ValuesBucket = {
      '字号档位': pref.字号档位,
      '阅读方向': pref.阅读方向,
      '最后著作标识': pref.最后著作标识,
      '最后章节标识': pref.最后章节标识,
      '更新时间': pref.更新时间
    };
    await RelationalStoreUtil.insert(TABLE_READING_PREF, values);
    Logger.info(MODULE, 'ReadingPreference saved');
  }

  static async getReadingPreference(): Promise<ReadingPreference | null> {
    const predicates: relationalStore.RdbPredicates = new relationalStore.RdbPredicates(TABLE_READING_PREF);
    const resultSet: relationalStore.ResultSet = await RelationalStoreUtil.query(TABLE_READING_PREF, predicates);
    try {
      if (resultSet.goToFirstRow()) {
        const pref: ReadingPreference = {
          字号档位: resultSet.getString(resultSet.getColumnIndex('字号档位')),
          阅读方向: resultSet.getString(resultSet.getColumnIndex('阅读方向')),
          最后著作标识: resultSet.getString(resultSet.getColumnIndex('最后著作标识')),
          最后章节标识: resultSet.getString(resultSet.getColumnIndex('最后章节标识')),
          更新时间: resultSet.getLong(resultSet.getColumnIndex('更新时间'))
        };
        return pref;
      }
      return null;
    } finally {
      resultSet.close();
    }
  }
}

/**
 * 辅助：解析 JSON 字符串数组
 */
function JsonParseStringArray(json: string): string[] {
  if (json.length === 0) {
    return [];
  }
  try {
    const parsed: Object = JSON.parse(json);
    if (Array.isArray(parsed)) {
      return parsed as string[];
    }
    return [];
  } catch (e) {
    return [];
  }
}

/**
 * 辅助：解析面包屑路径 JSON 数组
 */
function JsonParseBreadcrumbList(json: string): BreadcrumbItem[] {
  if (json.length === 0) {
    return [];
  }
  try {
    const parsed: Object = JSON.parse(json);
    if (Array.isArray(parsed)) {
      const arr: Object[] = parsed as Object[];
      const result: BreadcrumbItem[] = [];
      for (const item of arr) {
        const record: Record<string, Object> = item as Record<string, Object>;
        const bi: BreadcrumbItem = {
          type: JsonGetString(record, 'type'),
          id: JsonGetString(record, 'id'),
          name: JsonGetString(record, 'name')
        };
        result.push(bi);
      }
      return result;
    }
    return [];
  } catch (e) {
    return [];
  }
}

/**
 * 辅助：解析知识点引用 JSON 数组
 */
function JsonParseKpRefList(json: string): KnowledgePointRefDTO[] {
  if (json.length === 0) {
    return [];
  }
  try {
    const parsed: Object = JSON.parse(json);
    if (Array.isArray(parsed)) {
      const arr: Object[] = parsed as Object[];
      const result: KnowledgePointRefDTO[] = [];
      for (const item of arr) {
        const record: Record<string, Object> = item as Record<string, Object>;
        const ref: KnowledgePointRefDTO = {
          知识点标识: JsonGetString(record, '知识点标识'),
          知识点标题: JsonGetString(record, '知识点标题'),
          所属领域标识: JsonGetString(record, '所属领域标识'),
          所属领域名称: JsonGetString(record, '所属领域名称')
        };
        result.push(ref);
      }
      return result;
    }
    return [];
  } catch (e) {
    return [];
  }
}

/**
 * 辅助：解析课程章节树 JSON 数组
 */
function JsonParseCourseChapterList(json: string): CourseChapterNode[] {
  if (json.length === 0) {
    return [];
  }
  try {
    const parsed: Object = JSON.parse(json);
    if (Array.isArray(parsed)) {
      const arr: Object[] = parsed as Object[];
      const result: CourseChapterNode[] = [];
      for (const item of arr) {
        const record: Record<string, Object> = item as Record<string, Object>;
        const node: CourseChapterNode = {
          章节标识: JsonGetString(record, '章节标识'),
          章节标题: JsonGetString(record, '章节标题'),
          层级: JsonGetNumber(record, '层级'),
          章节内容: JsonGetString(record, '章节内容'),
          子章节: JsonParseCourseChapterList(JsonGetString(record, '子章节'))
        };
        result.push(node);
      }
      return result;
    }
    return [];
  } catch (e) {
    return [];
  }
}

/**
 * 辅助：从 Record 安全获取字符串
 */
function JsonGetString(record: Record<string, Object>, key: string): string {
  const value: Object | undefined = record[key];
  if (typeof value === 'string') {
    return value;
  }
  return '';
}

/**
 * 辅助：从 Record 安全获取数字
 */
function JsonGetNumber(record: Record<string, Object>, key: string): number {
  const value: Object | undefined = record[key];
  if (typeof value === 'number') {
    return value;
  }
  return 0;
}