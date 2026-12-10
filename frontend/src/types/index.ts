/**
 * 计算机知识查询软件 — 全量 API 类型定义
 *
 * 严格遵循 design.md 第 6.2 节接口清单 与 第 6.3 节类型安全定义示例。
 * 禁止 any 类型，所有 API 响应均显式 interface 类型约束。
 */

/* =========================================================================
 * 通用类型
 * ========================================================================= */

/** 上架状态枚举（design.md 5.3.1 / spec 第 6 章） */
export type StatusEnum = '上架' | '下架'

/** 用户角色枚举（spec.md 6.7） */
export type UserRole = '学习者' | '教师' | '内容管理员' | '系统管理员'

/** 用户状态枚举（spec.md 6.7） */
export type UserStatusEnum = '启用' | '禁用'

/** 搜索内容类型（design.md 6.3 SearchResultItem） */
export type SearchContentType = 'knowledge_point' | 'course' | 'book_chapter'

/** 分页请求参数 */
export interface PageParams {
  page: number
  pageSize: number
}

/** 分页列表响应 */
export interface PageResponse<T> {
  total: number
  list: T[]
}

/** 统一错误响应结构（design.md 6.1） */
export interface ErrorResponse {
  code: string
  message: string
  details?: unknown[]
}

/** 统一成功响应（泛型） */
export interface ApiResponse<T> {
  data: T
  code?: string
  message?: string
}

/* =========================================================================
 * 领域知识模块（design.md 6.2.1 / FR-01）
 * ========================================================================= */

/** 领域 DTO（design.md 6.3 DomainDTO） */
export interface DomainDTO {
  领域标识: string
  领域名称: string
  领域描述: string
  领域排序: number
  上架状态: StatusEnum
}

/** 知识主题树节点（design.md 6.2.1 领域知识主题树，递归结构） */
export interface KnowledgeTopicNode {
  主题标识: string
  主题名称: string
  所属领域标识: string
  父主题标识: string | null
  层级: number
  排序: number
  子主题: KnowledgeTopicNode[]
  知识点: KnowledgePointRefDTO[]
}

/** 知识点引用（用于树节点与关联推荐） */
export interface KnowledgePointRefDTO {
  知识点标识: string
  知识点标题: string
  所属领域标识: string
  所属领域名称: string
}

/** 面包屑路径项（design.md 6.3 KnowledgePointDetailDTO） */
export interface BreadcrumbPath {
  领域: string
  主题: string
  子主题: string
}

/** 知识点详情 DTO（design.md 6.3 KnowledgePointDetailDTO） */
export interface KnowledgePointDetailDTO {
  知识点标识: string
  知识点标题: string
  所属领域标识: string
  所属领域名称: string
  所属课程标识: string | null
  知识内容正文: string
  核心概念标签: string[]
  面包屑路径: BreadcrumbPath[]
  关联知识点列表: KnowledgePointRefDTO[]
}

/* =========================================================================
 * 课程模块（design.md 6.2.2 / FR-02）
 * ========================================================================= */

/** 专业 DTO */
export interface MajorDTO {
  专业标识: string
  专业名称: string
  专业描述: string
  专业排序: number
}

/** 课程 DTO */
export interface CourseDTO {
  课程标识: string
  课程名称: string
  所属专业标识: string
  课程描述: string
  课程排序: number
}

/** 课程章节树节点（design.md 6.2.2 课程章节树，递归结构，含章节内容） */
export interface CourseChapterNode {
  章节标识: string
  所属课程标识: string
  章节标题: string
  层级: number
  父章节标识: string | null
  排序: number
  /** 章节正文内容（design.md 4.2 FR-02.3 各章节内容） */
  章节内容?: string
  子章节: CourseChapterNode[]
  /** 该章节关联的知识点（FR-02.5 领域映射标识） */
  知识点: CourseKnowledgePointRefDTO[]
}

/** 课程章节内知识点引用（含领域映射标识，FR-02.5） */
export interface CourseKnowledgePointRefDTO {
  知识点标识: string
  知识点标题: string
  /** 所属领域映射标识（FR-02.5） */
  所属领域标识: string
  所属领域名称: string
}

/** 课程内检索结果项（design.md 6.2.2 CourseSearchResultDTO） */
export interface CourseSearchResultDTO {
  内容类型: 'chapter' | 'knowledge_point'
  标识: string
  标题: string
  摘要: string
  高亮片段: string
  相关度评分: number
}

/* =========================================================================
 * 著作阅读模块（design.md 6.2.3 / FR-03）
 * ========================================================================= */

/** 著作 DTO（design.md 6.2.3 著作列表） */
export interface BookDTO {
  著作标识: string
  书名: string
  作者: string
  /** 领域分类标识（spec 6.5 著作必须关联至少一个领域分类，后端 BookDTO.domainId 为单值 String） */
  领域分类标识: string
  领域分类名称: string
  简介: string
  /** 封面图标识（可空） */
  封面图标识: string | null
  上架状态: StatusEnum
}

/** 著作目录树节点（design.md 6.2.3 著作信息 目录树） */
export interface BookCatalogNode {
  章节标识: string
  所属著作标识: string
  章节标题: string
  层级: number
  父章节标识: string | null
  章节排序: number
  子章节: BookCatalogNode[]
}

/** 著作详情 DTO（design.md 6.2.3 著作信息 BookDetailDTO { 著作信息, 目录树 }） */
export interface BookDetailDTO {
  著作信息: BookDTO
  目录树: BookCatalogNode[]
}

/** 章节内容 DTO（design.md 6.2.3 ChapterContentDTO { 章节标题, 正文HTML, 高亮片段, 面包屑 }） */
export interface ChapterContentDTO {
  章节标识: string
  章节标题: string
  正文HTML: string
  高亮片段: string[]
  面包屑: { 章节: string }[]
}

/** 阅读进度 DTO（design.md 6.2.3 ReadingProgressDTO { 最后章节标识 }） */
export interface ReadingProgressDTO {
  记录标识?: string
  用户标识: string
  著作标识: string
  最后章节标识: string
  更新时间?: string
}

/** 阅读进度更新请求体（design.md 6.2.3 PUT reading-progress { 最后章节标识 }） */
export interface ReadingProgressUpdateRequest {
  最后章节标识: string
}

/** 阅读进度更新响应（design.md 6.2.3 { 记录标识 }） */
export interface ReadingProgressUpdateResponse {
  记录标识: string
}

/* =========================================================================
 * 搜索模块（design.md 6.2.4 / FR-04）
 * ========================================================================= */

/** 搜索结果项（design.md 6.3 SearchResultItem） */
export interface SearchResultItem {
  内容类型: SearchContentType
  标识: string
  标题: string
  摘要: string
  高亮片段: string
  领域标识: string
  相关度评分: number
}

/** 搜索结果 DTO（design.md 6.3 SearchResultDTO { total, list, 高亮关键词 }） */
export interface SearchResultDTO {
  total: number
  list: SearchResultItem[]
  高亮关键词: string
}

/** 搜索历史 DTO（design.md 6.2.4 搜索历史 响应 { list: SearchHistoryDTO[] }） */
export interface SearchHistoryDTO {
  记录标识: string
  用户标识: string | null
  关键词: string
  搜索时间: string
}

/** 搜索历史列表响应 */
export interface SearchHistoryResponse {
  list: SearchHistoryDTO[]
}

/** 搜索推荐词响应（FR-04.6 无结果推荐） */
export interface SearchSuggestResponse {
  热门搜索词: string[]
  相关领域: DomainDTO[]
}

/* =========================================================================
 * 用户与权限模块（design.md 6.2.5 / FR-05）
 * ========================================================================= */

/** 登录请求体（design.md 6.2.5 { 账号, 密码 }） */
export interface LoginRequest {
  账号: string
  密码: string
}

/** 登录响应（design.md 6.2.5 { token, 用户标识, 角色 }） */
export interface LoginResponse {
  token: string
  用户标识: string
  角色: UserRole
}

/** 会话状态 DTO（design.md 6.2.5 SessionDTO { 用户标识, 角色, 状态 }） */
export interface SessionDTO {
  用户标识: string
  角色: UserRole
  状态: UserStatusEnum
}

/** 退出响应（design.md 6.2.5 { success }） */
export interface LogoutResponse {
  success: boolean
}

/* =========================================================================
 * 内容管理模块（design.md 6.2.6 / FR-06）
 * ========================================================================= */

/** 知识点创建 DTO（design.md 6.2.6 KnowledgePointCreateDTO） */
export interface KnowledgePointCreateDTO {
  知识点标题: string
  所属领域标识: string
  所属课程标识?: string | null
  知识内容正文: string
  核心概念标签?: string[]
  关联知识点标识列表?: string[]
  上架状态?: StatusEnum
}

/** 知识点更新 DTO（design.md 6.2.6 KnowledgePointUpdateDTO） */
export interface KnowledgePointUpdateDTO {
  知识点标题?: string
  所属领域标识?: string
  所属课程标识?: string | null
  知识内容正文?: string
  核心概念标签?: string[]
  关联知识点标识列表?: string[]
}

/** ID 响应（design.md 6.2.6 { 知识点标识 }） */
export interface IdResponse {
  标识: string
}

/** 上下架请求体（design.md 6.2.6 { 上架状态 }） */
export interface StatusUpdateRequest {
  上架状态: StatusEnum
}

/** 通用成功响应（design.md 6.2.6 { success }） */
export interface SuccessResponse {
  success: boolean
}

/** 著作创建 DTO（design.md 6.2.6 POST /admin/books） */
export interface BookCreateDTO {
  书名: string
  作者: string
  简介: string
  领域分类标识: string[]
  封面图标识?: string | null
  上架状态?: StatusEnum
}

/** 章节创建 DTO（design.md 6.2.6 POST /admin/books/{bookId}/chapters） */
export interface BookChapterCreateDTO {
  章节标题: string
  层级: number
  父章节标识?: string | null
  章节正文: string
  章节排序: number
}

/** 审计日志 DTO（design.md 6.2.6 审计日志查询） */
export interface AuditLogDTO {
  记录标识: string
  操作人: string
  操作时间: string
  操作内容: string
  IP: string
}

/* =========================================================================
 * 用户管理模块（design.md 6.2.7 / FR-05）
 * ========================================================================= */

/** 用户 DTO */
export interface UserDTO {
  用户标识: string
  账号: string
  角色: UserRole
  状态: UserStatusEnum
  创建时间: string
}

/** 创建用户请求体 */
export interface UserCreateRequest {
  账号: string
  密码: string
  角色: UserRole
  状态?: UserStatusEnum
}

/* =========================================================================
 * 前端状态层类型（T-030）
 * ========================================================================= */

/** 会话状态 */
export interface SessionState {
  token: string | null
  用户标识: string | null
  角色: UserRole | null
  账号: string | null
  状态: UserStatusEnum | null
}

/** 阅读字号档位（FR-03.6 小/中/大三档） */
export type FontSizeLevel = 'small' | 'medium' | 'large'

/** 阅读偏好 */
export interface ReadingPreference {
  字号档位: FontSizeLevel
  /** 各著作最后阅读章节位置（bookId -> chapterId） */
  进度缓存: Record<string, string>
}