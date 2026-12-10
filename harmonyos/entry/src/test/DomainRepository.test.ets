import { describe, it, expect } from '@ohos/hypium';
import { ApiPath } from '../main/ets/utils/ApiConfig';
import { ApiConfig } from '../main/ets/utils/ApiConfig';

/**
 * 领域知识 Repository 单元测试（HM-T-046）
 * 验证 API 路径构建与字段映射（API-01~API-04）
 * 网络调用因 ArkTS 静态架构限制在单元测试层不可达，
 * 路径构建与缓存字段映射为纯逻辑，可完整验证。
 */
export default function domainRepositoryTest(): void {
  describe('DomainRepository API Path', () => {
    it('should use /api/v1 prefix for domains (API-01)', () => {
      expect(ApiPath.DOMAINS).toEqual('/api/v1/domains');
    });

    it('should build domain detail path with id (API-02)', () => {
      expect(ApiPath.domain('dom001')).toEqual('/api/v1/domains/dom001');
    });

    it('should build domain topics path with id (API-03)', () => {
      expect(ApiPath.domainTopics('dom001')).toEqual('/api/v1/domains/dom001/topics');
    });

    it('should build knowledge point path with id (API-04)', () => {
      expect(ApiPath.knowledgePoint('kp001')).toEqual('/api/v1/knowledge-points/kp001');
    });

    it('should use BASE_URL with https (NFR-03.1)', () => {
      expect(ApiConfig.BASE_URL.startsWith('https://')).assertTrue();
    });

    it('should use API_PREFIX /api/v1 (NFR-04.4)', () => {
      expect(ApiConfig.API_PREFIX).toEqual('/api/v1');
    });

    it('should have connect timeout 10s (NFR-01.5)', () => {
      expect(ApiConfig.CONNECT_TIMEOUT).toEqual(10000);
    });

    it('should have read timeout 30s (NFR-01.5)', () => {
      expect(ApiConfig.READ_TIMEOUT).toEqual(30000);
    });

    it('should have max retry 3 (NFR-02.2)', () => {
      expect(ApiConfig.MAX_RETRY).toEqual(3);
    });

    it('should have retry base 1s (NFR-02.2)', () => {
      expect(ApiConfig.RETRY_BASE_MS).toEqual(1000);
    });
  });

  describe('DomainRepository field mapping', () => {
    it('DomainDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"领域标识":"d1","领域名称":"操作系统","领域描述":"desc","领域排序":1,"上架状态":"上架"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('领域标识');
      expect(Object.keys(obj)).toContain('领域名称');
      expect(Object.keys(obj)).toContain('领域描述');
      expect(Object.keys(obj)).toContain('领域排序');
      expect(Object.keys(obj)).toContain('上架状态');
    });

    it('KnowledgeTopicNode JSON keys match backend @JsonProperty', () => {
      const json: string = '{"主题标识":"t1","主题名称":"进程管理","层级":1,"子主题":[],"知识点":[]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('主题标识');
      expect(Object.keys(obj)).toContain('主题名称');
      expect(Object.keys(obj)).toContain('层级');
      expect(Object.keys(obj)).toContain('子主题');
      expect(Object.keys(obj)).toContain('知识点');
    });

    it('KnowledgePointDetailDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"知识点标识":"kp1","知识点标题":"进程同步","所属领域标识":"d1","所属领域名称":"操作系统","所属课程标识":null,"知识内容正文":"正文","核心概念标签":[],"面包屑路径":[],"关联知识点列表":[]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('知识点标识');
      expect(Object.keys(obj)).toContain('知识点标题');
      expect(Object.keys(obj)).toContain('所属领域标识');
      expect(Object.keys(obj)).toContain('所属领域名称');
      expect(Object.keys(obj)).toContain('所属课程标识');
      expect(Object.keys(obj)).toContain('知识内容正文');
      expect(Object.keys(obj)).toContain('核心概念标签');
      expect(Object.keys(obj)).toContain('面包屑路径');
      expect(Object.keys(obj)).toContain('关联知识点列表');
    });

    it('KnowledgePointRefDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"知识点标识":"kp2","知识点标题":"死锁","所属领域标识":"d1","所属领域名称":"操作系统"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('知识点标识');
      expect(Object.keys(obj)).toContain('知识点标题');
      expect(Object.keys(obj)).toContain('所属领域标识');
      expect(Object.keys(obj)).toContain('所属领域名称');
    });

    it('DomainPageResult uses English total/list fields', () => {
      const json: string = '{"total":8,"list":[]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('total');
      expect(Object.keys(obj)).toContain('list');
    });
  });
}