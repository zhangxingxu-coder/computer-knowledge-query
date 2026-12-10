import { relationalStore } from '@kit.ArkData';
import { common } from '@kit.AbilityKit';
import { Logger } from '../utils/Logger';

const MODULE: string = 'RelationalStoreUtil';
const STORE_CONFIG: relationalStore.StoreConfig = {
  name: 'ckq_cache.db',
  securityLevel: relationalStore.SecurityLevel.S1
};

/**
 * SQL 建表语句
 * 四张本地缓存表：KnowledgePointCache、ChapterCache、CourseChapterCache、ReadingPreference
 * 对应 design.md §6.3 本地缓存模型
 */
const SQL_CREATE_KP_CACHE: string = `
CREATE TABLE IF NOT EXISTS knowledge_point_cache (
  知识点标识 TEXT PRIMARY KEY,
  知识点标题 TEXT NOT NULL,
  所属领域标识 TEXT NOT NULL,
  所属领域名称 TEXT NOT NULL,
  所属课程标识 TEXT,
  知识内容正文 TEXT NOT NULL,
  核心概念标签 TEXT,
  面包屑路径 TEXT NOT NULL,
  关联知识点列表 TEXT,
  缓存时间 INTEGER NOT NULL,
  缓存来源 TEXT NOT NULL
)`;

const SQL_CREATE_CHAPTER_CACHE: string = `
CREATE TABLE IF NOT EXISTS chapter_cache (
  章节标识 TEXT PRIMARY KEY,
  著作标识 TEXT NOT NULL,
  章节标题 TEXT NOT NULL,
  正文HTML TEXT NOT NULL,
  高亮片段 TEXT,
  面包屑 TEXT NOT NULL,
  缓存时间 INTEGER NOT NULL,
  缓存来源 TEXT NOT NULL
)`;

const SQL_CREATE_COURSE_CHAPTER_CACHE: string = `
CREATE TABLE IF NOT EXISTS course_chapter_cache (
  章节标识 TEXT PRIMARY KEY,
  课程标识 TEXT NOT NULL,
  章节标题 TEXT NOT NULL,
  层级 INTEGER NOT NULL,
  章节内容 TEXT,
  子章节 TEXT,
  缓存时间 INTEGER NOT NULL
)`;

const SQL_CREATE_READING_PREFERENCE: string = `
CREATE TABLE IF NOT EXISTS reading_preference (
  著作标识 TEXT PRIMARY KEY,
  字号档位 TEXT NOT NULL DEFAULT 'medium',
  阅读方向 TEXT NOT NULL DEFAULT 'portrait',
  最后章节标识 TEXT,
  更新时间 INTEGER NOT NULL
)`;

/**
 * 结构化存储封装
 * 基于 @ohos.data.relationalStore
 * 用于离线缓存（知识点、章节、课程章节、阅读偏好）
 * MFR-01.4/02.3/03.6 离线缓存
 */
export class RelationalStoreUtil {
  private static store: relationalStore.RdbStore | null = null;

  /**
   * 初始化数据库并建表
   */
  static async init(context: common.UIAbilityContext): Promise<void> {
    RelationalStoreUtil.store = await relationalStore.getRdbStore(context, STORE_CONFIG);
    await RelationalStoreUtil.store.executeSql(SQL_CREATE_KP_CACHE);
    await RelationalStoreUtil.store.executeSql(SQL_CREATE_CHAPTER_CACHE);
    await RelationalStoreUtil.store.executeSql(SQL_CREATE_COURSE_CHAPTER_CACHE);
    await RelationalStoreUtil.store.executeSql(SQL_CREATE_READING_PREFERENCE);
    Logger.info(MODULE, 'RelationalStore initialized, 4 tables created');
  }

  private static getStore(): relationalStore.RdbStore {
    if (RelationalStoreUtil.store === null) {
      throw new Error('RelationalStoreUtil 未初始化，请先调用 init()');
    }
    return RelationalStoreUtil.store;
  }

  /**
   * 插入或更新记录（replace）
   */
  static async insert(table: string, values: relationalStore.ValuesBucket): Promise<number> {
    const store: relationalStore.RdbStore = RelationalStoreUtil.getStore();
    const rowId: number = await store.insert(table, values, relationalStore.ConflictResolution.ON_CONFLICT_REPLACE);
    return rowId;
  }

  /**
   * 查询记录
   */
  static async query(
    table: string,
    predicates: relationalStore.RdbPredicates
  ): Promise<relationalStore.ResultSet> {
    const store: relationalStore.RdbStore = RelationalStoreUtil.getStore();
    const resultSet: relationalStore.ResultSet = await store.query(predicates);
    return resultSet;
  }

  /**
   * 删除记录
   */
  static async delete(table: string, predicates: relationalStore.RdbPredicates): Promise<number> {
    const store: relationalStore.RdbStore = RelationalStoreUtil.getStore();
    const count: number = await store.delete(predicates);
    return count;
  }

  /**
   * 更新记录
   */
  static async update(
    table: string,
    values: relationalStore.ValuesBucket,
    predicates: relationalStore.RdbPredicates
  ): Promise<number> {
    const store: relationalStore.RdbStore = RelationalStoreUtil.getStore();
    const count: number = await store.update(values, predicates, relationalStore.ConflictResolution.ON_CONFLICT_REPLACE);
    return count;
  }

  /**
   * 执行 SQL（用于建表等）
   */
  static async executeSql(sql: string): Promise<void> {
    const store: relationalStore.RdbStore = RelationalStoreUtil.getStore();
    await store.executeSql(sql);
  }

  /**
   * LRU 淘汰：删除最旧的 N 条记录（R-M07 缓存容量管理）
   * @param table 表名
   * @param timeField 时间字段名
   * @param keepCount 保留条数
   */
  static async lruEvict(table: string, timeField: string, keepCount: number): Promise<number> {
    const store: relationalStore.RdbStore = RelationalStoreUtil.getStore();
    // SQL: 删除按时间排序超出 keepCount 的记录
    const sql: string = `DELETE FROM ${table} WHERE rowid NOT IN (
      SELECT rowid FROM ${table} ORDER BY ${timeField} DESC LIMIT ${keepCount}
    )`;
    await store.executeSql(sql);
    return keepCount;
  }
}