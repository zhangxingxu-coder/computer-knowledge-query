import { describe, it, expect } from '@ohos/hypium';
import { ContentAdminViewModel } from '../main/ets/viewmodels/ContentAdminViewModel';

/**
 * 内容管理 ViewModel 单元测试（HM-T-046）
 * 覆盖纯业务逻辑方法：
 * - 字段校验失败分支（FR-06.4）：createKnowledgePoint/updateKnowledgePoint 校验失败时 return
 * - 表单字段更新 updateFormField（ArkTS switch 逐字段处理）
 * - 截图保护开关 setScreenshotGuard（MFR-06.4）
 * - 著作录入校验分支（createBook 标题为空）
 * 网络调用分支由 ContentAdminRepository 测试覆盖。
 */
export default function contentAdminViewModelTest(): void {
  describe('ContentAdminViewModel', () => {
    it('should initialize with default form state', () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      expect(vm.kpForm.title).toEqual('');
      expect(vm.kpForm.domainId).toEqual('');
      expect(vm.kpForm.content).toEqual('');
      expect(vm.kpForm.status).toEqual('上架');
      expect(vm.kpForm.conceptTags.length).toEqual(0);
      expect(vm.bookForm.title).toEqual('');
      expect(vm.bookForm.status).toEqual('上架');
      expect(vm.validationErrors.length).toEqual(0);
      expect(vm.contentList.length).toEqual(0);
      expect(vm.auditLogs.length).toEqual(0);
      expect(vm.screenshotGuardEnabled).assertFalse();
      expect(vm.isLoading).assertFalse();
      expect(vm.error).toBeNull();
      expect(vm.success).toBeNull();
    });

    it('should validate knowledge point and reject empty title (FR-06.4)', async () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      // 表单默认 title='' 为空 → 校验失败
      await vm.createKnowledgePoint();
      // 校验失败：validationErrors 非空，error 设置，不调用网络
      expect(vm.validationErrors.length).toBeGreaterThan(0);
      expect(vm.error).toEqual('请补全必填字段');
      expect(vm.isLoading).assertFalse();
    });

    it('should validate knowledge point and reject empty domainId (FR-06.4)', async () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      // 设置 title 但 domainId 仍为空
      vm.updateFormField('title', '测试知识点');
      await vm.createKnowledgePoint();
      expect(vm.validationErrors).toContain('领域标识');
      expect(vm.error).toEqual('请补全必填字段');
    });

    it('should validate knowledge point and reject empty content (FR-06.4)', async () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      vm.updateFormField('title', '测试知识点');
      vm.updateFormField('domainId', 'dom001');
      // content 仍为空
      await vm.createKnowledgePoint();
      expect(vm.validationErrors).toContain('知识内容正文');
      expect(vm.error).toEqual('请补全必填字段');
    });

    it('should update title field via updateFormField', () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      vm.updateFormField('title', '进程同步');
      expect(vm.kpForm.title).toEqual('进程同步');
      // 其他字段保持不变
      expect(vm.kpForm.domainId).toEqual('');
      expect(vm.kpForm.content).toEqual('');
      expect(vm.kpForm.status).toEqual('上架');
    });

    it('should update domainId field via updateFormField', () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      vm.updateFormField('domainId', 'dom001');
      expect(vm.kpForm.domainId).toEqual('dom001');
    });

    it('should update content field via updateFormField', () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      vm.updateFormField('content', '正文内容');
      expect(vm.kpForm.content).toEqual('正文内容');
    });

    it('should update status field via updateFormField', () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      vm.updateFormField('status', '下架');
      expect(vm.kpForm.status).toEqual('下架');
    });

    it('should ignore unknown field in updateFormField (default branch)', () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      const before: string = vm.kpForm.title;
      vm.updateFormField('unknownField', 'value');
      // 未知字段不改变任何状态
      expect(vm.kpForm.title).toEqual(before);
    });

    it('should preserve other fields when updating one field', () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      vm.updateFormField('title', '标题A');
      vm.updateFormField('domainId', 'dom002');
      vm.updateFormField('content', '正文B');
      // 更新 title 后 domainId 和 content 保持
      expect(vm.kpForm.title).toEqual('标题A');
      expect(vm.kpForm.domainId).toEqual('dom002');
      expect(vm.kpForm.content).toEqual('正文B');
    });

    it('should reject book creation with empty title (FR-06.4)', async () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      // bookForm.title 默认为空
      await vm.createBook();
      expect(vm.validationErrors).toContain('标题');
      expect(vm.error).toEqual('请补全必填字段');
      expect(vm.isLoading).assertFalse();
    });

    it('should set screenshot guard enabled (MFR-06.4)', () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      vm.setScreenshotGuard(true);
      expect(vm.screenshotGuardEnabled).assertTrue();
      vm.setScreenshotGuard(false);
      expect(vm.screenshotGuardEnabled).assertFalse();
    });

    it('should reject updateKnowledgePoint with empty form (FR-06.4)', async () => {
      const vm: ContentAdminViewModel = new ContentAdminViewModel();
      await vm.updateKnowledgePoint('kp001');
      expect(vm.validationErrors.length).toBeGreaterThan(0);
      expect(vm.error).toEqual('请补全必填字段');
    });
  });
}