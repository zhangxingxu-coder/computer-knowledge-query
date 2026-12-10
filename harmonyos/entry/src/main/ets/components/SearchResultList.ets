import { SearchResultItem } from '../models/SearchResultDTO';
import { SearchResultCard } from './SearchResultCard';

/**
 * 搜索结果列表组件
 * 结果卡片列表，分页懒加载（MFR-04.4）
 */
@ComponentV2
export struct SearchResultList {
  @Param results: SearchResultItem[] = [];
  @Param isLoadingMore: boolean = false;
  @Event onResultClick: (item: SearchResultItem) => void = () => {};
  @Event onReachEnd: () => void = () => {};

  build() {
    List({ space: 8 }) {
      ForEach(this.results, (item: SearchResultItem) => {
        ListItem() {
          SearchResultCard({
            item: item,
            onResultClick: () => {
              this.onResultClick(item);
            }
          })
        }
      }, (item: SearchResultItem, index: number) => `${item.标识}-${index}`)

      if (this.isLoadingMore) {
        ListItem() {
          Row() {
            LoadingProgress()
              .width(24)
              .height(24)
            Text('加载更多...')
              .fontSize(12)
              .margin({ left: 8 })
          }
          .width('100%')
          .height(48)
          .justifyContent(FlexAlign.Center)
        }
      }
    }
    .width('100%')
    .layoutWeight(1)
    .onReachEnd(() => {
      this.onReachEnd();
    })
  }
}