import { RouterUtil, RouteName } from '../router/RouterConfig';
import { CourseChapterTree } from '../components/CourseChapterTree';
import { DomainMappingBadge } from '../components/DomainMappingBadge';
import { EmptyState } from '../components/EmptyState';
import { CourseViewModel } from '../viewmodels/CourseViewModel';
import { CourseRepository } from '../repositories/CourseRepository';
import { CourseChapterNode } from '../models/CourseChapterNode';

/**
 * 课程章节页
 * CourseChapterTree 可折叠章节树 + 右滑返回上级（MFR-02.2）
 * 调用 API-07 GET /api/v1/courses/{courseId}（FR-02.3）
 * DomainMappingBadge 领域映射（FR-02.5）
 * 离线缓存（MFR-02.3）
 */
@Entry
@Component
export struct CourseChapterPage {
  @State vm: CourseViewModel = new CourseViewModel();
  @State courseId: string = '';

  aboutToAppear(): void {
    const params: Record<string, string>[] | undefined = RouterUtil.getStack()?.getParamByName(RouteName.COURSE_CHAPTER) as Record<string, string>[] | undefined;
    if (params !== undefined && params.length > 0) {
      const param = params[0] as Record<string, string>;
      this.courseId = param.courseId as string;
    }
    this.vm.loadChapters(this.courseId);
  }

  build() {
    Column() {
      // 顶部导航
      Row() {
        Text('←')
          .fontSize(22)
          .onClick(() => {
            RouterUtil.pop();
          })
        Text('课程章节')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
        Blank()
        Text('搜索')
          .fontSize(14)
          .fontColor($r('app.color.primary_color'))
          .onClick(() => {
            RouterUtil.push(RouteName.COURSE_SEARCH, { courseId: this.courseId });
          })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      // 领域映射标识
      DomainMappingBadge({ domainName: '数据结构', domainId: 'ds' })
        .margin({ left: 12, top: 8 })

      if (this.vm.error !== null) {
        EmptyState({
          message: this.vm.error,
          actionText: '返回',
          onAction: () => {
            RouterUtil.pop();
          }
        })
      } else if (this.vm.isLoading && this.vm.chapterTree.length === 0) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else {
        CourseChapterTree({
          nodes: this.vm.chapterTree,
          expandedChapters: this.vm.expandedChapters,
          onChapterToggle: (chapterId: string) => {
            this.vm.toggleChapter(chapterId);
          },
          onChapterClick: (chapter: CourseChapterNode) => {
            // 缓存章节内容（MFR-02.3）
            CourseRepository.cacheCourseChapter(chapter.章节标识, this.courseId, chapter);
          },
          onSwipeBack: () => {
            RouterUtil.pop();
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}