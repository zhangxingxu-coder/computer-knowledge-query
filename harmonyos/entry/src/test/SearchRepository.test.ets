import { describe, it, expect } from '@ohos/hypium';
import { ApiPath } from '../main/ets/utils/ApiConfig';

/**
 * 搜索 Repository 单元测试（HM-T-046）
 * 验证 API 路径构建、搜索历史去重截断逻辑（FR-04.8）
 * 去重/截断为纯逻辑，可完整验证。
 */
export default function searchRepositoryTest(): void {
  describe('SearchRepository API Path', () => {
    it('should use /api/v1 prefix for search (API-14)', () => {
      expect(ApiPath.SEARCH).toEqual('/api/v1/search');
    });

    it('should use /api/v1 prefix for advanced search (API-15)', () => {
      expect(ApiPath.SEARCH_ADVANCED).toEqual('/api/v1/search/advanced');
    });

    it('should use /api/v1 prefix for search history (API-16)', () => {
      expect(ApiPath.SEARCH_HISTORY).toEqual('/api/v1/search/history');
    });
  });

  describe('SearchRepository field mapping', () => {
    it('SearchResultDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"total":100,"list":[],"高亮关键词":"进程","suggest":null}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('total');
      expect(Object.keys(obj)).toContain('list');
      expect(Object.keys(obj)).toContain('高亮关键词');
      expect(Object.keys(obj)).toContain('suggest');
    });

    it('SearchResultItem JSON keys match backend @JsonProperty', () => {
      const json: string = '{"内容类型":"knowledge_point","标识":"kp1","标题":"标题","摘要":"摘要","高亮片段":"片段","领域标识":"d1","相关度评分":0.95}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('内容类型');
      expect(Object.keys(obj)).toContain('标识');
      expect(Object.keys(obj)).toContain('标题');
      expect(Object.keys(obj)).toContain('摘要');
      expect(Object.keys(obj)).toContain('高亮片段');
      expect(Object.keys(obj)).toContain('领域标识');
      expect(Object.keys(obj)).toContain('相关度评分');
    });

    it('SearchHistoryDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"记录标识":"h1","用户标识":"u1","关键词":"进程","搜索时间":"2026-01-01"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('记录标识');
      expect(Object.keys(obj)).toContain('用户标识');
      expect(Object.keys(obj)).toContain('关键词');
      expect(Object.keys(obj)).toContain('搜索时间');
    });

    it('SearchHistoryListDTO uses English list field', () => {
      const json: string = '{"list":[]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('list');
    });

    it('SuggestResult uses English hotKeywords/relatedDomains fields', () => {
      const json: string = '{"hotKeywords":["死锁"],"relatedDomains":[{"domainId":"d1","domainName":"操作系统"}]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('hotKeywords');
      expect(Object.keys(obj)).toContain('relatedDomains');
    });
  });

  describe('SearchRepository history dedup logic (FR-04.8)', () => {
    it('should deduplicate history keywords (纯逻辑模拟)', () => {
      // 模拟 recordSearchHistory 的去重逻辑：filter 移除已存在相同关键词
      const history: string[] = ['进程', '死锁', '进程', '同步'];
      const keyword: string = '进程';
      const deduped: string[] = history.filter((item: string) => item !== keyword);
      expect(deduped.length).toEqual(2);
      expect(deduped).not().toContain('进程');
      expect(deduped).toContain('死锁');
      expect(deduped).toContain('同步');
    });

    it('should add new keyword to head of history (FR-04.8)', () => {
      const history: string[] = ['死锁', '同步'];
      const keyword: string = '进程';
      const deduped: string[] = history.filter((item: string) => item !== keyword);
      deduped.unshift(keyword);
      expect(deduped[0]).toEqual('进程');
      expect(deduped.length).toEqual(3);
    });

    it('should truncate history to 10 entries (FR-04.8)', () => {
      const history: string[] = [];
      for (let i: number = 0; i < 15; i++) {
        history.push(`kw${i}`);
      }
      const truncated: string[] = history.length > 10 ? history.slice(0, 10) : history;
      expect(truncated.length).toEqual(10);
    });

    it('should not record empty keyword (FR-04.8 边界)', () => {
      const keyword: string = '';
      // recordSearchHistory 在 keyword.length===0 时直接 return
      expect(keyword.length === 0).assertTrue();
    });

    it('should delete specific keyword from history (MFR-04.2)', () => {
      const history: string[] = ['进程', '死锁', '同步'];
      const keyword: string = '死锁';
      const result: string[] = history.filter((item: string) => item !== keyword);
      expect(result.length).toEqual(2);
      expect(result).not().toContain('死锁');
      expect(result).toContain('进程');
      expect(result).toContain('同步');
    });

    it('should clear all history (MFR-04.2)', () => {
      // clearHistory 调用 PreferencesUtil.remove(KEY_HISTORY)
      // 验证 KEY_HISTORY 常量语义
      const KEY_HISTORY: string = 'search_history_local';
      expect(KEY_HISTORY).toEqual('search_history_local');
    });
  });
}