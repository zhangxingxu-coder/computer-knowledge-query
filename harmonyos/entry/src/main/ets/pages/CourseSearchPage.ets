import { RouterUtil, RouteName } from '../router/RouterConfig';
import { CourseSearchBar } from '../components/CourseSearchBar';
import { SearchResultList } from '../components/SearchResultList';
import { HighlightText } from '../components/HighlightText';
import { EmptyState } from '../components/EmptyState';
import { CourseViewModel } from '../viewmodels/CourseViewModel';
import { CourseSearchResultDTO } from '../models/CourseSearchResultDTO';

/**
 * 课程内检索页
 * CourseSearchBar + SearchResultList
 * 调用 API-08 GET /api/v1/courses/{courseId}/search（FR-02.4）
 */
@Entry
@Component
export struct CourseSearchPage {
  @State vm: CourseViewModel = new CourseViewModel();
  @State courseId: string = '';
  @State keyword: string = '';

  aboutToAppear(): void {
    const params: Record<string, string>[] | undefined = RouterUtil.getStack()?.getParamByName(RouteName.COURSE_SEARCH) as Record<string, string>[] | undefined;
    if (params !== undefined && params.length > 0) {
      const param = params[0] as Record<string, string>;
      this.courseId = param.courseId as string;
    }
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
        Text('课程内检索')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      // 搜索框
      CourseSearchBar({
        keyword: this.keyword,
        onKeywordChange: (v: string) => {
          this.keyword = v;
        },
        onSearch: () => {
          this.vm.searchInCourse(this.courseId, this.keyword);
        }
      })

      if (this.vm.error !== null) {
        EmptyState({ message: this.vm.error })
      } else if (this.vm.isLoading) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else if (this.vm.searchResults.length === 0) {
        EmptyState({ message: '输入关键词检索课程内容' })
      } else {
        List({ space: 8 }) {
          ForEach(this.vm.searchResults, (result: CourseSearchResultDTO) => {
            ListItem() {
              Column() {
                Text(result.标题)
                  .fontSize(15)
                  .fontColor($r('app.color.primary_color'))
                HighlightText({ text: result.高亮片段, keyword: this.keyword })

                  .margin({ top: 4 })
                Text(`相关度: ${result.相关度评分.toFixed(2)}`)
                  .fontSize(11)
                  .fontColor($r('app.color.text_secondary'))
                  .margin({ top: 2 })
              }
              .width('100%')
              .padding(12)
              .backgroundColor($r('app.color.card_background'))
              .borderRadius(8)
            }
          }, (result: CourseSearchResultDTO, index: number) => `${index}`)
        }
        .width('100%')
        .layoutWeight(1)
        .padding({ left: 12, right: 12 })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}