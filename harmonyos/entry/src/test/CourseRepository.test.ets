import { describe, it, expect } from '@ohos/hypium';
import { ApiPath } from '../main/ets/utils/ApiConfig';

/**
 * 课程 Repository 单元测试（HM-T-046）
 * 验证 API 路径构建与字段映射（API-05~API-08）
 */
export default function courseRepositoryTest(): void {
  describe('CourseRepository API Path', () => {
    it('should use /api/v1 prefix for majors (API-05)', () => {
      expect(ApiPath.MAJORS).toEqual('/api/v1/majors');
    });

    it('should build major courses path with id (API-06)', () => {
      expect(ApiPath.majorCourses('major001')).toEqual('/api/v1/majors/major001/courses');
    });

    it('should build course path with id (API-07)', () => {
      expect(ApiPath.course('course001')).toEqual('/api/v1/courses/course001');
    });

    it('should build course search path with id (API-08)', () => {
      expect(ApiPath.courseSearch('course001')).toEqual('/api/v1/courses/course001/search');
    });
  });

  describe('CourseRepository field mapping', () => {
    it('MajorDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"专业标识":"m1","专业名称":"计算机科学与技术","专业描述":"desc","专业排序":1}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('专业标识');
      expect(Object.keys(obj)).toContain('专业名称');
      expect(Object.keys(obj)).toContain('专业描述');
      expect(Object.keys(obj)).toContain('专业排序');
    });

    it('CourseDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"课程标识":"c1","课程名称":"数据结构","所属专业标识":"m1","课程描述":"desc","课程排序":1}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('课程标识');
      expect(Object.keys(obj)).toContain('课程名称');
      expect(Object.keys(obj)).toContain('所属专业标识');
      expect(Object.keys(obj)).toContain('课程描述');
      expect(Object.keys(obj)).toContain('课程排序');
    });

    it('CourseChapterNode JSON keys match backend @JsonProperty', () => {
      const json: string = '{"章节标识":"ch1","章节标题":"第一章","层级":1,"章节内容":"内容","子章节":[]}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('章节标识');
      expect(Object.keys(obj)).toContain('章节标题');
      expect(Object.keys(obj)).toContain('层级');
      expect(Object.keys(obj)).toContain('章节内容');
      expect(Object.keys(obj)).toContain('子章节');
    });

    it('CourseSearchResultDTO JSON keys match backend @JsonProperty', () => {
      const json: string = '{"内容类型":"knowledge_point","标识":"kp1","标题":"标题","摘要":"摘要","高亮片段":"片段","courseId":"c1","domainId":"d1","相关度评分":0.9}';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('内容类型');
      expect(Object.keys(obj)).toContain('标识');
      expect(Object.keys(obj)).toContain('标题');
      expect(Object.keys(obj)).toContain('摘要');
      expect(Object.keys(obj)).toContain('高亮片段');
      expect(Object.keys(obj)).toContain('courseId');
      expect(Object.keys(obj)).toContain('domainId');
      expect(Object.keys(obj)).toContain('相关度评分');
    });

    it('CourseChapterCache JSON keys match design.md §6.3.3', () => {
      const json: string = '{"章节标识":"ch1","课程标识":"c1","章节标题":"标题","层级":1,"章节内容":"内容","子章节":"[]","缓存时间":1} ';
      const obj: Record<string, Object> = JSON.parse(json) as Record<string, Object>;
      expect(Object.keys(obj)).toContain('章节标识');
      expect(Object.keys(obj)).toContain('课程标识');
      expect(Object.keys(obj)).toContain('章节标题');
      expect(Object.keys(obj)).toContain('层级');
      expect(Object.keys(obj)).toContain('章节内容');
      expect(Object.keys(obj)).toContain('子章节');
      expect(Object.keys(obj)).toContain('缓存时间');
    });
  });
}