import { describe, it, expect } from '@ohos/hypium';
import { CourseViewModel } from '../main/ets/viewmodels/CourseViewModel';

/**
 * 课程浏览 ViewModel 单元测试（HM-T-046）
 * 覆盖纯业务逻辑方法：章节展开/折叠切换（MFR-02.2）
 */
export default function courseViewModelTest(): void {
  describe('CourseViewModel', () => {
    it('should initialize with empty state', () => {
      const vm: CourseViewModel = new CourseViewModel();
      expect(vm.majorList.length).toEqual(0);
      expect(vm.courseList.length).toEqual(0);
      expect(vm.chapterTree.length).toEqual(0);
      expect(vm.expandedChapters.size).toEqual(0);
      expect(vm.searchResults.length).toEqual(0);
      expect(vm.isLoading).assertFalse();
      expect(vm.error).toBeNull();
    });

    it('should add chapter to expanded set when toggled from collapsed', () => {
      const vm: CourseViewModel = new CourseViewModel();
      vm.toggleChapter('ch-001');
      expect(vm.expandedChapters.has('ch-001')).assertTrue();
      expect(vm.expandedChapters.size).toEqual(1);
    });

    it('should remove chapter from expanded set when toggled from expanded', () => {
      const vm: CourseViewModel = new CourseViewModel();
      vm.toggleChapter('ch-001');
      vm.toggleChapter('ch-001');
      expect(vm.expandedChapters.has('ch-001')).assertFalse();
      expect(vm.expandedChapters.size).toEqual(0);
    });

    it('should manage multiple expanded chapters independently', () => {
      const vm: CourseViewModel = new CourseViewModel();
      vm.toggleChapter('ch-1');
      vm.toggleChapter('ch-2');
      vm.toggleChapter('ch-3');
      expect(vm.expandedChapters.size).toEqual(3);
      vm.toggleChapter('ch-2');
      expect(vm.expandedChapters.size).toEqual(2);
      expect(vm.expandedChapters.has('ch-1')).assertTrue();
      expect(vm.expandedChapters.has('ch-2')).assertFalse();
      expect(vm.expandedChapters.has('ch-3')).assertTrue();
    });

    it('should toggle same chapter repeatedly without side effects', () => {
      const vm: CourseViewModel = new CourseViewModel();
      for (let i: number = 0; i < 5; i++) {
        vm.toggleChapter('ch-repeat');
      }
      // 奇数次 toggle → 展开
      expect(vm.expandedChapters.has('ch-repeat')).assertTrue();
      expect(vm.expandedChapters.size).toEqual(1);
    });

    it('should produce new Set instance on each toggle', () => {
      const vm: CourseViewModel = new CourseViewModel();
      const ref1: Set<string> = vm.expandedChapters;
      vm.toggleChapter('c1');
      const ref2: Set<string> = vm.expandedChapters;
      expect(ref1.size).toEqual(0);
      expect(ref2.size).toEqual(1);
    });
  });
}