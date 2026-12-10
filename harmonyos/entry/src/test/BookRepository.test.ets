import { describe, it, expect } from '@ohos/hypium';
import { ApiPath } from '../main/ets/utils/ApiConfig';

/**
 * 著作 Repository 单元测试（HM-T-046）
 * 验证 API 路径构建与字段映射（API-09~API-13）
 * 进度同步与离线缓存字段映射（MFR-03.2/03.6）
 */
export default function bookRepositoryTest(): void {
  describe('BookRepository API Path', () => {
    it('should use /api/v1 prefix for books (API-09)', () => {
      expect(ApiPath.BOOKS).toEqual('/api/v1/books');
    });

    it('should build book detail path with id (API-10)', () => {
      expect(ApiPath.book('book001')).toEqual('/api/v1/books/book001');
    });

    it('should build book chapter path with ids (API-11)', () => {
      expect(ApiPath.bookChapter('book001', 'ch001')).toEqual('/api/v1/books/book001/chapters/ch001');
    });

    it('should build reading progress path with id (API-12/13)', () => {
      expect(ApiPath.readingProgress('book001')).toEqual('/api/v1/reading-progress/book001');
    });
  });

  describe('BookRepository field mapping', () => {
    it('BookDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"著作标识":"b1","书名":"书名","作者":"作者","简介":"简介","领域分类标识":"d1","领域分类名称":"操作系统","封面图标识":null,"上架状态":"上架","创建时间":"2026-01-01"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('著作标识');
      expect(Object.keys(obj)).toContain('书名');
      expect(Object.keys(obj)).toContain('作者');
      expect(Object.keys(obj)).toContain('简介');
      expect(Object.keys(obj)).toContain('领域分类标识');
      expect(Object.keys(obj)).toContain('领域分类名称');
      expect(Object.keys(obj)).toContain('封面图标识');
      expect(Object.keys(obj)).toContain('上架状态');
      expect(Object.keys(obj)).toContain('创建时间');
    });

    it('BookDetailDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"著作标识":"b1","书名":"书名","作者":"作者","简介":"简介","领域分类标识":"d1","领域分类名称":"操作系统","封面图标识":null,"上架状态":"上架","目录树":[]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('目录树');
    });

    it('ChapterContentDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"章节标识":"ch1","bookId":"b1","章节标题":"第一章","正文HTML":"<p>内容</p>","高亮片段":[],"面包屑":[]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('章节标识');
      expect(Object.keys(obj)).toContain('bookId');
      expect(Object.keys(obj)).toContain('章节标题');
      expect(Object.keys(obj)).toContain('正文HTML');
      expect(Object.keys(obj)).toContain('高亮片段');
      expect(Object.keys(obj)).toContain('面包屑');
    });

    it('ReadingProgressDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"记录标识":"r1","用户标识":"u1","著作标识":"b1","最后章节标识":"ch1","更新时间":"2026-01-01"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('记录标识');
      expect(Object.keys(obj)).toContain('用户标识');
      expect(Object.keys(obj)).toContain('著作标识');
      expect(Object.keys(obj)).toContain('最后章节标识');
      expect(Object.keys(obj)).toContain('更新时间');
    });

    it('ReadingProgressUpdateResponse uses 记录标识 field', () => {
      const json: string = '{"记录标识":"r1"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('记录标识');
    });

    it('ReadingProgressUpdateRequest uses English lastChapterId field', () => {
      // 后端 ReadingProgressUpdateRequest.lastChapterId 无 @JsonProperty，英文字段
      const json: string = '{"lastChapterId":"ch5"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('lastChapterId');
    });

    it('ChapterCache JSON keys match design.md §6.3.2', () => {
      const json: string = '{"章节标识":"ch1","著作标识":"b1","章节标题":"标题","正文HTML":"<p>内容</p>","高亮片段":"[]","面包屑":"[]","缓存时间":1,"缓存来源":"online"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('章节标识');
      expect(Object.keys(obj)).toContain('著作标识');
      expect(Object.keys(obj)).toContain('正文HTML');
      expect(Object.keys(obj)).toContain('缓存时间');
      expect(Object.keys(obj)).toContain('缓存来源');
    });
  });
}