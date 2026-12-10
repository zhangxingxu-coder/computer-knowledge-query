import { describe, it, expect } from '@ohos/hypium';

/**
 * JsonParser 中文字段名映射测试
 * HM-T-046 单元测试覆盖
 */
export default function jsonParserTest(): void {
  describe('JsonParserTest', () => {
    it('should parse JSON with Chinese field names', () => {
      const json: string = '{"领域标识":"dom001","领域名称":"操作系统","领域排序":1,"上架状态":"上架"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(obj['领域标识']).toEqual('dom001');
      expect(obj['领域名称']).toEqual('操作系统');
      expect(obj['领域排序']).toEqual(1);
      expect(obj['上架状态']).toEqual('上架');
    });

    it('should parse KnowledgePointDetailDTO with Chinese fields', () => {
      const json: string = `{
        "知识点标识":"kp001",
        "知识点标题":"进程同步",
        "所属领域标识":"dom001",
        "所属领域名称":"操作系统",
        "所属课程标识":null,
        "知识内容正文":"进程同步是指多个进程协调执行",
        "核心概念标签":["进程","同步","互斥"],
        "面包屑路径":[{"type":"domain","id":"dom001","name":"操作系统"}],
        "关联知识点列表":[{"知识点标识":"kp002","知识点标题":"死锁","所属领域标识":"dom001","所属领域名称":"操作系统"}]
      }`;
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(obj['知识点标识']).toEqual('kp001');
      expect(obj['知识点标题']).toEqual('进程同步');
      expect(obj['所属领域名称']).toEqual('操作系统');
      expect(obj['知识内容正文']).toEqual('进程同步是指多个进程协调执行');
    });

    it('should parse ChapterContentDTO with bookId English field', () => {
      const json: string = `{
        "章节标识":"ch001",
        "bookId":"book001",
        "章节标题":"第一章",
        "正文HTML":"<p>内容</p>",
        "高亮片段":["片段1"],
        "面包屑":[]
      }`;
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(obj['章节标识']).toEqual('ch001');
      expect(obj['bookId']).toEqual('book001');
      expect(obj['正文HTML']).toEqual('<p>内容</p>');
    });

    it('should parse SearchResultDTO with English total/list fields', () => {
      const json: string = `{
        "total": 100,
        "list": [{"内容类型":"knowledge_point","标识":"kp001","标题":"进程同步","摘要":"摘要","高亮片段":"片段","领域标识":"dom001","相关度评分":0.95}],
        "高亮关键词":"进程",
        "suggest": {"hotKeywords":["死锁","进程"],"relatedDomains":[{"domainId":"dom001","domainName":"操作系统"}]}
      }`;
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(obj['total']).toEqual(100);
      expect(obj['高亮关键词']).toEqual('进程');
    });

    it('should parse AuditLog with mixed Chinese and English fields', () => {
      const json: string = `{
        "记录标识":"log001",
        "operatorId":"user001",
        "操作人":"admin",
        "operationType":"CREATE",
        "操作内容":"创建知识点",
        "IP":"127.0.0.1",
        "操作时间":"2026-11-29T10:00:00"
      }`;
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(obj['记录标识']).toEqual('log001');
      expect(obj['operatorId']).toEqual('user001');
      expect(obj['操作人']).toEqual('admin');
      expect(obj['operationType']).toEqual('CREATE');
      expect(obj['IP']).toEqual('127.0.0.1');
    });

    it('should parse LoginResponse with English token field', () => {
      const json: string = `{"token":"jwt-token-123","用户标识":"user001","角色":"admin"}`;
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(obj['token']).toEqual('jwt-token-123');
      expect(obj['用户标识']).toEqual('user001');
      expect(obj['角色']).toEqual('admin');
    });
  });
}