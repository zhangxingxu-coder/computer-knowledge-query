import { RouterUtil, RouteName } from '../router/RouterConfig';
import { SearchBar } from '../components/SearchBar';
import { TypeFilter } from '../components/TypeFilter';
import { SearchResultList } from '../components/SearchResultList';
import { SearchHistoryList } from '../components/SearchHistoryList';
import { NoResultGuide } from '../components/NoResultGuide';
import { EmptyState } from '../components/EmptyState';
import { SpeechRecognizerUtil, SpeechRecognizerCallback } from '../platform/SpeechRecognizerUtil';
import { SearchViewModel } from '../viewmodels/SearchViewModel';
import { SearchResultItem } from '../models/SearchResultDTO';
import { SearchHistoryDTO } from '../models/SearchHistoryDTO';

/**
 * 搜索结果页
 * SearchBar + TypeFilter + SearchResultList 懒加载（MFR-04.4）
 * SearchResultCard 点击跳转（MFR-04.3）
 * SearchHistoryList 单条删除/清空（MFR-04.2）
 * NoResultGuide 无结果提示（FR-04.6）
 * 调用 API-14 GET /api/v1/search 相关度排序（FR-04.2）
 * 语音输入搜索（MFR-04.1）
 */
@Entry
@Component
export struct SearchResultPage {
  @State vm: SearchViewModel = new SearchViewModel();
  @State keyword: string = '';
  @State localHistory: SearchHistoryDTO[] = [];

  aboutToAppear(): void {
    this.vm.loadHistory().then(() => {
      this.localHistory = this.buildHistoryDtos(this.vm.history);
    });
  }

  private buildHistoryDtos(keywords: string[]): SearchHistoryDTO[] {
    const dtos: SearchHistoryDTO[] = [];
    for (let i = 0; i < keywords.length; i++) {
      const dto: SearchHistoryDTO = {
        记录标识: keywords[i],
        用户标识: '',
        关键词: keywords[i],
        搜索时间: ''
      };
      dtos.push(dto);
    }
    return dtos;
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
        Text('全文检索')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
        Blank()
        Text('高级')
          .fontSize(14)
          .fontColor($r('app.color.primary_color'))
          .onClick(() => {
            RouterUtil.push(RouteName.ADVANCED_SEARCH);
          })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

      // 搜索框（含语音输入）
      SearchBar({
        keyword: this.keyword,
        onKeywordChange: (v: string) => {
          this.keyword = v;
        },
        onSearch: () => {
          this.vm.search(this.keyword).then(() => {
            this.localHistory = this.buildHistoryDtos(this.vm.history);
          });
        },
        onVoiceInput: () => {
          this.startVoiceInput();
        }
      })

      // 类型筛选器
      TypeFilter({
        selectedType: this.vm.typeFilter,
        onTypeChange: (type: string) => {
          this.vm.setTypeFilter(type);
          if (this.keyword.length > 0) {
            this.vm.search(this.keyword, type);
          }
        }
      })

      if (this.vm.error !== null) {
        EmptyState({ message: this.vm.error })
      } else if (this.vm.isLoading && this.vm.results.length === 0) {
        Column() {
          LoadingProgress()
            .width(40)
            .height(40)
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      } else if (this.vm.results.length === 0 && this.vm.keyword.length === 0) {
        // 展示搜索历史
        SearchHistoryList({
          history: this.localHistory,
          onHistoryClick: (word: string) => {
            this.keyword = word;
            this.vm.search(word).then(() => {
              this.localHistory = this.buildHistoryDtos(this.vm.history);
            });
          },
          onDeleteItem: (recordId: string) => {
            this.vm.deleteHistory(recordId).then(() => {
              this.localHistory = this.buildHistoryDtos(this.vm.history);
            });
          },
          onClearAll: () => {
            this.vm.clearHistory().then(() => {
              this.localHistory = [];
            });
          }
        })
      } else if (this.vm.results.length === 0) {
        // 无结果引导
        NoResultGuide({
          keyword: this.vm.keyword,
          hotKeywords: this.vm.suggest !== null ? this.vm.suggest.hotKeywords : [],
          onRecommendClick: (word: string) => {
            this.keyword = word;
            this.vm.search(word);
          }
        })
      } else {
        // 搜索结果列表
        SearchResultList({
          results: this.vm.results,
          isLoadingMore: this.vm.isLoadingMore,
          onResultClick: (item: SearchResultItem) => {
            this.onResultClick(item);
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

  /**
   * 语音输入搜索（MFR-04.1）
   */
  private startVoiceInput(): void {
    const callback: SpeechRecognizerCallback = {
      onResult: (text: string) => {
        this.keyword = text;
        this.vm.search(text);
      },
      onError: (message: string) => {
        this.vm.error = message;
      }
    };
    SpeechRecognizerUtil.startListening(callback);
  }

  /**
   * 结果卡片点击跳转（MFR-04.3）
   */
  private onResultClick(item: SearchResultItem): void {
    if (item.内容类型 === 'knowledge_point') {
      RouterUtil.push(RouteName.KNOWLEDGE_POINT_DETAIL, { knowledgePointId: item.标识 });
    } else if (item.内容类型 === 'book_chapter') {
      RouterUtil.push(RouteName.BOOK_READER, { chapterId: item.标识, q: this.keyword });
    } else if (item.内容类型 === 'course') {
      RouterUtil.push(RouteName.COURSE_CHAPTER, { courseId: item.标识 });
    }
  }
}