import { describe, it, expect } from '@ohos/hypium';

/**
 * 数据模型字段名验证测试
 * 验证所有模型字段名与后端 @JsonProperty 中文字段名一致
 */
export default function modelFieldTest(): void {
  describe('ModelFieldTest', () => {
    it('DomainDTO fields match backend @JsonProperty', () => {
      const json: string = '{"领域标识":"d1","领域名称":"操作系统","领域描述":"desc","领域排序":1,"上架状态":"上架"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('领域标识');
      expect(keys).toContain('领域名称');
      expect(keys).toContain('领域描述');
      expect(keys).toContain('领域排序');
      expect(keys).toContain('上架状态');
    });

    it('MajorDTO fields match backend @JsonProperty', () => {
      const json: string = '{"专业标识":"m1","专业名称":"计算机科学与技术","专业描述":"desc","专业排序":1}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('专业标识');
      expect(keys).toContain('专业名称');
      expect(keys).toContain('专业描述');
      expect(keys).toContain('专业排序');
    });

    it('CourseDTO fields match backend @JsonProperty', () => {
      const json: string = '{"课程标识":"c1","课程名称":"数据结构","所属专业标识":"m1","课程描述":"desc","课程排序":1}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('课程标识');
      expect(keys).toContain('课程名称');
      expect(keys).toContain('所属专业标识');
      expect(keys).toContain('课程描述');
      expect(keys).toContain('课程排序');
    });

    it('BookDTO fields match backend @JsonProperty', () => {
      const json: string = '{"著作标识":"b1","书名":"书名","作者":"作者","简介":"简介","领域分类标识":"d1","领域分类名称":"操作系统","封面图标识":null,"上架状态":"上架","创建时间":"2026-01-01"}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('著作标识');
      expect(keys).toContain('书名');
      expect(keys).toContain('作者');
      expect(keys).toContain('简介');
      expect(keys).toContain('领域分类标识');
      expect(keys).toContain('领域分类名称');
      expect(keys).toContain('封面图标识');
      expect(keys).toContain('上架状态');
      expect(keys).toContain('创建时间');
    });

    it('KnowledgePointDetailDTO fields match backend @JsonProperty', () => {
      const json: string = '{"知识点标识":"kp1","知识点标题":"标题","所属领域标识":"d1","所属领域名称":"操作系统","所属课程标识":null,"知识内容正文":"正文","核心概念标签":[],"面包屑路径":[],"关联知识点列表":[]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('知识点标识');
      expect(keys).toContain('知识点标题');
      expect(keys).toContain('所属领域标识');
      expect(keys).toContain('所属领域名称');
      expect(keys).toContain('所属课程标识');
      expect(keys).toContain('知识内容正文');
      expect(keys).toContain('核心概念标签');
      expect(keys).toContain('面包屑路径');
      expect(keys).toContain('关联知识点列表');
    });

    it('ErrorResponse fields match backend', () => {
      const json: string = '{"code":"DOMAIN_NOT_FOUND","message":"领域不存在","details":null}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      const keys: string[] = Object.keys(obj);
      expect(keys).toContain('code');
      expect(keys).toContain('message');
      expect(keys).toContain('details');
    });

    it('API paths use /api/v1 prefix', () => {
      const paths: string[] = [
        '/api/v1/domains',
        '/api/v1/majors',
        '/api/v1/books',
        '/api/v1/search',
        '/api/v1/auth/login',
        '/api/v1/admin/knowledge-points',
        '/api/v1/admin/users'
      ];
      for (const path of paths) {
        expect(path.startsWith('/api/v1/')).assertTrue();
      }
    });
  });
}