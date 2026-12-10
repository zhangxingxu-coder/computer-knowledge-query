import { BreadcrumbItem } from './BreadcrumbItem';
import { KnowledgePointRefDTO } from './KnowledgePointRefDTO';
import { CourseChapterNode } from './CourseChapterNode';

/**
 * 知识点缓存实体
 * 后端字段（与 KnowledgePointDetailDTO 一致）+ 本地管理字段
 * design.md §6.3.1
 */
export interface KnowledgePointCache {
  知识点标识: string;
  知识点标题: string;
  所属领域标识: string;
  所属领域名称: string;
  所属课程标识: string | null;
  知识内容正文: string;
  核心概念标签: string[];
  面包屑路径: BreadcrumbItem[];
  关联知识点列表: KnowledgePointRefDTO[];
  缓存时间: number;
  缓存来源: string;
}

/**
 * 章节缓存实体
 * 后端字段（与 ChapterContentDTO 一致）+ 本地管理字段
 * design.md §6.3.2
 */
export interface ChapterCache {
  章节标识: string;
  著作标识: string;
  章节标题: string;
  正文HTML: string;
  高亮片段: string[];
  面包屑: BreadcrumbItem[];
  缓存时间: number;
  缓存来源: string;
}

/**
 * 课程章节缓存实体
 * design.md §6.3.3
 */
export interface CourseChapterCache {
  章节标识: string;
  课程标识: string;
  章节标题: string;
  层级: number;
  章节内容: string;
  子章节: CourseChapterNode[];
  缓存时间: number;
}

/**
 * 阅读偏好实体
 * design.md §6.3.4
 */
export interface ReadingPreference {
  字号档位: string;
  阅读方向: string;
  最后著作标识: string | null;
  最后章节标识: string | null;
  更新时间: number;
}

/**
 * 字号档位常量
 */
export class FontSizeLevel {
  static readonly SMALL: string = 'small';
  static readonly MEDIUM: string = 'medium';
  static readonly LARGE: string = 'large';
}

/**
 * 阅读方向常量
 */
export class ReadingOrientation {
  static readonly PORTRAIT: string = 'portrait';
  static readonly LANDSCAPE: string = 'landscape';
}

/**
 * 缓存来源常量
 */
export class CacheSource {
  static readonly ONLINE: string = 'online';
}