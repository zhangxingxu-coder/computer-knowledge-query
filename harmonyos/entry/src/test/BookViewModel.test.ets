import { describe, it, expect } from '@ohos/hypium';
import { BookViewModel } from '../main/ets/viewmodels/BookViewModel';
import { FontSizeLevel, ReadingOrientation } from '../main/ets/models/OfflineCacheModels';

/**
 * 著作阅读 ViewModel 单元测试（HM-T-046）
 * 覆盖纯业务逻辑方法：目录展开/折叠、字号档位常量、阅读方向常量
 * MFR-03.3/03.4/03.5 阅读偏好
 */
export default function bookViewModelTest(): void {
  describe('BookViewModel', () => {
    it('should initialize with default reading preferences', () => {
      const vm: BookViewModel = new BookViewModel();
      expect(vm.bookList.length).toEqual(0);
      expect(vm.bookDetail).toBeNull();
      expect(vm.chapterContent).toBeNull();
      expect(vm.readingProgress).toBeNull();
      expect(vm.fontSizeLevel).toEqual(FontSizeLevel.MEDIUM);
      expect(vm.orientation).toEqual(ReadingOrientation.PORTRAIT);
      expect(vm.expandedChapters.size).toEqual(0);
      expect(vm.isLoading).assertFalse();
      expect(vm.error).toBeNull();
    });

    it('should use FontSizeLevel constants matching design.md §6.3.4', () => {
      expect(FontSizeLevel.SMALL).toEqual('small');
      expect(FontSizeLevel.MEDIUM).toEqual('medium');
      expect(FontSizeLevel.LARGE).toEqual('large');
    });

    it('should use ReadingOrientation constants matching design.md §6.3.4', () => {
      expect(ReadingOrientation.PORTRAIT).toEqual('portrait');
      expect(ReadingOrientation.LANDSCAPE).toEqual('landscape');
    });

    it('should toggle chapter expand/collapse state', () => {
      const vm: BookViewModel = new BookViewModel();
      vm.toggleChapter('bk-ch-1');
      expect(vm.expandedChapters.has('bk-ch-1')).assertTrue();
      vm.toggleChapter('bk-ch-1');
      expect(vm.expandedChapters.has('bk-ch-1')).assertFalse();
      expect(vm.expandedChapters.size).toEqual(0);
    });

    it('should manage multiple expanded chapters', () => {
      const vm: BookViewModel = new BookViewModel();
      vm.toggleChapter('c1');
      vm.toggleChapter('c2');
      expect(vm.expandedChapters.size).toEqual(2);
      vm.toggleChapter('c1');
      expect(vm.expandedChapters.size).toEqual(1);
      expect(vm.expandedChapters.has('c2')).assertTrue();
    });

    it('should default fontSizeLevel to MEDIUM (MFR-03.5)', () => {
      const vm: BookViewModel = new BookViewModel();
      expect(vm.fontSizeLevel).toEqual('medium');
    });

    it('should default orientation to PORTRAIT (MFR-03.4)', () => {
      const vm: BookViewModel = new BookViewModel();
      expect(vm.orientation).toEqual('portrait');
    });
  });
}