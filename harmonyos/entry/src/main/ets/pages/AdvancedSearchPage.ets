import { RouterUtil, RouteName } from '../router/RouterConfig';
import { AdvancedSearchForm } from '../components/AdvancedSearchForm';
import { SearchResultList } from '../components/SearchResultList';
import { EmptyState } from '../components/EmptyState';
import { SearchViewModel } from '../viewmodels/SearchViewModel';
import { SearchResultItem } from '../models/SearchResultDTO';
import { AdvancedSearchParams } from '../repositories/SearchRepository';

/**
 * 高级检索页
 * AdvancedSearchForm 领域/课程/著作/类型组合筛选（FR-04.4）
 * 调用 API-15 GET /api/v1/search/advanced
 */
@Entry
@Component
export struct AdvancedSearchPage {
  @State vm: SearchViewModel = new SearchViewModel();
  @State keyword: string = '';
  @State domainId: string = '';
  @State courseId: string = '';
  @State bookId: string = '';
  @State type: string = '';

  build() {
    Column() {
      // 顶部导航
      Row() {
        Text('←')
          .fontSize(22)
          .onClick(() => {
            RouterUtil.pop();
          })
        Text('高级检索')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      // 高级检索表单
      AdvancedSearchForm({
        keyword: this.keyword,
        domainId: this.domainId,
        courseId: this.courseId,
        bookId: this.bookId,
        type: this.type,
        onKeywordChange: (v: string) => {
          this.keyword = v;
        },
        onDomainChange: (v: string) => {
          this.domainId = v;
        },
        onCourseChange: (v: string) => {
          this.courseId = v;
        },
        onBookChange: (v: string) => {
          this.bookId = v;
        },
        onTypeChange: (v: string) => {
          this.type = v;
        },
        onSubmit: () => {
          const params: AdvancedSearchParams = {
            keyword: this.keyword,
            domainId: this.domainId,
            courseId: this.courseId,
            bookId: this.bookId,
            type: this.type,
            page: 1,
            pageSize: 10
          };
          this.vm.advancedSearch(params);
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
      } else if (this.vm.results.length === 0) {
        EmptyState({ message: '输入条件执行检索' })
      } else {
        SearchResultList({
          results: this.vm.results,
          isLoadingMore: this.vm.isLoadingMore,
          onResultClick: (item: SearchResultItem) => {
            if (item.内容类型 === 'knowledge_point') {
              RouterUtil.push(RouteName.KNOWLEDGE_POINT_DETAIL, { knowledgePointId: item.标识 });
            } else if (item.内容类型 === 'book_chapter') {
              RouterUtil.push(RouteName.BOOK_READER, { chapterId: item.标识 });
            }
          },
          onReachEnd: () => {
            this.vm.loadMore();
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}