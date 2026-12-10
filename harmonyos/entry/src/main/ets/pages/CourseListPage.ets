import { RouterUtil, RouteName } from '../router/RouterConfig';
import { RefreshContainer } from '../components/RefreshContainer';
import { CourseCardSwiper } from '../components/CourseCardSwiper';
import { EmptyState } from '../components/EmptyState';
import { CourseViewModel } from '../viewmodels/CourseViewModel';
import { CourseDTO } from '../models/CourseDTO';

/**
 * 课程列表页
 * RefreshContainer 下拉刷新（MFR-02.4）
 * CourseCardSwiper 横向滑动卡片（MFR-02.1）
 * 调用 API-06 GET /api/v1/majors/{majorId}/courses，每专业 ≥6 门课程（FR-02.2）
 */
@Entry
@Component
export struct CourseListPage {
  @State vm: CourseViewModel = new CourseViewModel();
  @State majorId: string = '';
  @State isRefreshing: boolean = false;

  aboutToAppear(): void {
    const params: Record<string, string>[] | undefined = RouterUtil.getStack()?.getParamByName(RouteName.COURSE_LIST) as Record<string, string>[] | undefined;
    if (params !== undefined && params.length > 0) {
      const param = params[0] as Record<string, string>;
      this.majorId = param.majorId as string;
    }
    this.vm.loadCourses(this.majorId);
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
        Text('课程列表')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      if (this.vm.error !== null) {
        EmptyState({
          message: this.vm.error,
          actionText: '返回',
          onAction: () => {
            RouterUtil.pop();
          }
        })
      } else {
        RefreshContainer({
          isRefreshing: $isRefreshing,
          onRefresh: () => {
            this.vm.loadCourses(this.majorId).then(() => {
              this.isRefreshing = false;
            });
          },
          content: () => {
            this.CourseListContent()
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }

  @Builder
  CourseListContent() {
    if (this.vm.isLoading && this.vm.courseList.length === 0) {
      Column() {
        LoadingProgress()
          .width(40)
          .height(40)
      }
      .width('100%')
      .height('100%')
      .justifyContent(FlexAlign.Center)
    } else if (this.vm.courseList.length === 0) {
      EmptyState({ message: '暂无课程数据' })
    } else {
      Column() {
        // 横向滑动卡片
        CourseCardSwiper({
          courses: this.vm.courseList,
          onCourseClick: (course: CourseDTO) => {
            RouterUtil.push(RouteName.COURSE_CHAPTER, { courseId: course.课程标识 });
          }
        })

        // 课程列表
        Text('全部课程')
          .fontSize(14)
          .fontWeight(FontWeight.Medium)
          .width('100%')
          .padding({ left: 12, top: 12 })
        List({ space: 8 }) {
          ForEach(this.vm.courseList, (course: CourseDTO) => {
            ListItem() {
              Column() {
                Text(course.课程名称)
                  .fontSize(15)
                  .fontColor($r('app.color.text_primary'))
                Text(course.课程描述)
                  .fontSize(12)
                  .fontColor($r('app.color.text_secondary'))
                  .margin({ top: 4 })
              }
              .width('100%')
              .padding(12)
              .backgroundColor($r('app.color.card_background'))
              .borderRadius(8)
              .onClick(() => {
                RouterUtil.push(RouteName.COURSE_CHAPTER, { courseId: course.课程标识 });
              })
            }
          }, (course: CourseDTO) => course.课程标识)
        }
        .width('100%')
        .layoutWeight(1)
        .padding({ left: 12, right: 12 })
      }
      .width('100%')
      .height('100%')
    }
  }
}