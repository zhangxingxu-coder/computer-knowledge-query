import { RouterUtil, RouteName } from '../router/RouterConfig';
import { MajorList } from '../components/MajorList';
import { EmptyState } from '../components/EmptyState';
import { CourseViewModel } from '../viewmodels/CourseViewModel';
import { MajorDTO } from '../models/MajorDTO';

/**
 * 专业列表页
 * 调用 API-05 GET /api/v1/majors，展示 ≥5 个专业（FR-02.1）
 */
@Entry
@Component
export struct MajorListPage {
  @State vm: CourseViewModel = new CourseViewModel();

  aboutToAppear(): void {
    this.vm.loadMajors();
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
        Text('专业列表')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      if (this.vm.error !== null) {
        EmptyState({ message: this.vm.error })
      } else if (this.vm.isLoading && this.vm.majorList.length === 0) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else {
        MajorList({
          majors: this.vm.majorList,
          onMajorClick: (major: MajorDTO) => {
            RouterUtil.push(RouteName.COURSE_LIST, { majorId: major.专业标识 });
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}