import { describe, it, expect } from '@ohos/hypium';
import { DomainViewModel } from '../main/ets/viewmodels/DomainViewModel';

/**
 * 领域知识 ViewModel 单元测试（HM-T-046）
 * 覆盖纯业务逻辑方法：主题树展开/折叠状态切换（MFR-01.2）
 * 网络依赖方法因 ArkTS 静态架构限制在单元测试层不可达，
 * 其逻辑分支由 Repository/工具类测试覆盖。
 */
export default function domainViewModelTest(): void {
  describe('DomainViewModel', () => {
    it('should initialize with empty state', () => {
      const vm: DomainViewModel = new DomainViewModel();
      expect(vm.domainList.length).toEqual(0);
      expect(vm.expandedTopics.size).toEqual(0);
      expect(vm.knowledgePoint).toBeNull();
      expect(vm.relatedPoints.length).toEqual(0);
      expect(vm.isLoading).assertFalse();
      expect(vm.error).toBeNull();
    });

    it('should add topic to expanded set when toggled from collapsed', () => {
      const vm: DomainViewModel = new DomainViewModel();
      vm.toggleTopic('topic-001');
      expect(vm.expandedTopics.has('topic-001')).assertTrue();
      expect(vm.expandedTopics.size).toEqual(1);
    });

    it('should remove topic from expanded set when toggled from expanded', () => {
      const vm: DomainViewModel = new DomainViewModel();
      vm.toggleTopic('topic-001');
      expect(vm.expandedTopics.has('topic-001')).assertTrue();
      vm.toggleTopic('topic-001');
      expect(vm.expandedTopics.has('topic-001')).assertFalse();
      expect(vm.expandedTopics.size).toEqual(0);
    });

    it('should toggle topic state repeatedly (MFR-01.2 记忆展开/折叠)', () => {
      const vm: DomainViewModel = new DomainViewModel();
      vm.toggleTopic('topic-a');
      vm.toggleTopic('topic-b');
      expect(vm.expandedTopics.size).toEqual(2);
      expect(vm.expandedTopics.has('topic-a')).assertTrue();
      expect(vm.expandedTopics.has('topic-b')).assertTrue();
      vm.toggleTopic('topic-a');
      expect(vm.expandedTopics.size).toEqual(1);
      expect(vm.expandedTopics.has('topic-a')).assertFalse();
      expect(vm.expandedTopics.has('topic-b')).assertTrue();
    });

    it('should keep expanded topics immutable across toggle (new Set each time)', () => {
      const vm: DomainViewModel = new DomainViewModel();
      const before: Set<string> = vm.expandedTopics;
      vm.toggleTopic('topic-x');
      const after: Set<string> = vm.expandedTopics;
      // 每次 toggle 生成新 Set，原引用不变（@Trace 响应式触发）
      expect(before.size).toEqual(0);
      expect(after.size).toEqual(1);
    });

    it('should handle toggle of empty topic id', () => {
      const vm: DomainViewModel = new DomainViewModel();
      vm.toggleTopic('');
      expect(vm.expandedTopics.has('')).assertTrue();
      expect(vm.expandedTopics.size).toEqual(1);
    });
  });
}