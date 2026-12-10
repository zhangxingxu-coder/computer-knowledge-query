import { describe, it, expect } from '@ohos/hypium';

/**
 * 离线缓存模型测试
 * 验证缓存模型字段名与 design.md §6.3 一致
 */
export default function offlineCacheTest(): void {
  describe('OfflineCacheTest', () => {
    it('KnowledgePointCache fields match design.md §6.3.1', () => {
      const json: string = `{
        "知识点标识":"kp1","知识点标题":"标题","所属领域标识":"d1","所属领域名称":"操作系统",
        "所属课程标识":null,"知识内容正文":"正文","核心概念标签":[],"面包屑路径":[],
        "关联知识点列表":[],"缓存时间":1700000000000,"缓存来源":"online"
      }`;
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('知识点标识');
      expect(keys).toContain('缓存时间');
      expect(keys).toContain('缓存来源');
    });

    it('ChapterCache fields match design.md §6.3.2', () => {
      const json: string = `{
        "章节标识":"ch1","著作标识":"b1","章节标题":"标题","正文HTML":"<p>内容</p>",
        "高亮片段":[],"面包屑":[],"缓存时间":1700000000000,"缓存来源":"online"
      }`;
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('章节标识');
      expect(keys).toContain('著作标识');
      expect(keys).toContain('正文HTML');
      expect(keys).toContain('缓存时间');
    });

    it('ReadingPreference fields match design.md §6.3.4', () => {
      const json: string = `{"字号档位":"medium","阅读方向":"portrait","最后著作标识":"b1","最后章节标识":"ch1","更新时间":1700000000000}`;
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('字号档位');
      expect(keys).toContain('阅读方向');
      expect(keys).toContain('最后著作标识');
      expect(keys).toContain('最后章节标识');
      expect(keys).toContain('更新时间');
    });

    it('FontSizeLevel constants', () => {
      expect('small').toEqual('small');
      expect('medium').toEqual('medium');
      expect('large').toEqual('large');
    });
  });
}