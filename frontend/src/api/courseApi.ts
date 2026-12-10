/**
 * 计算机知识查询软件 — 课程 API
 *
 * 严格遵循 design.md 第 6.2.2 节接口清单（FR-02）
 */

import { get } from './client'
import type {
  MajorDTO,
  CourseDTO,
  CourseChapterNode,
  CourseSearchResultDTO,
  PageResponse,
} from '@/types'

/**
 * GET /api/v1/majors — 专业列表
 * 返回 ≥5 个专业（FR-02.1）
 */
export function fetchMajors(): Promise<PageResponse<MajorDTO>> {
  return get<PageResponse<MajorDTO>>('/majors')
}

/**
 * GET /api/v1/majors/{majorId}/courses — 专业课程列表
 * 返回该专业 ≥6 门课程；专业不存在返回 404"专业不存在"（FR-02.2/FR-02.6）
 */
export function fetchMajorCourses(majorId: string): Promise<PageResponse<CourseDTO>> {
  return get<PageResponse<CourseDTO>>(`/majors/${encodeURIComponent(majorId)}/courses`)
}

/**
 * GET /api/v1/courses/{courseId} — 课程章节树
 * 返回课程知识章节结构及各章节内容（FR-02.3）
 */
export function fetchCourseChapters(courseId: string): Promise<CourseChapterNode[]> {
  return get<CourseChapterNode[]>(`/courses/${encodeURIComponent(courseId)}`)
}

/**
 * GET /api/v1/courses/{courseId}/search — 课程内检索
 * 在课程范围内检索匹配章节与知识点（FR-02.4）
 */
export function searchInCourse(
  courseId: string,
  q: string,
  page: number,
  pageSize: number,
): Promise<PageResponse<CourseSearchResultDTO>> {
  return get<PageResponse<CourseSearchResultDTO>>(
    `/courses/${encodeURIComponent(courseId)}/search`,
    { q, page, pageSize },
  )
}