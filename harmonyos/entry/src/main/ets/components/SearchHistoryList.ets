import { SearchHistoryDTO } from '../models/SearchHistoryDTO';

/**
 * 搜索历史列表组件
 * 最近 10 条历史，单条左滑删除 + 一键清空（MFR-04.2）
 */
@ComponentV2
export struct SearchHistoryList {
  @Param history: SearchHistoryDTO[] = [];
  @Event onHistoryClick: (keyword: string) => void = () => {};
  @Event onDeleteItem: (recordId: string) => void = () => {};
  @Event onClearAll: () => void = () => {};

  build() {
    Column() {
      Row() {
        Text('搜索历史')
          .fontSize(14)
          .fontWeight(FontWeight.Medium)
        Blank()
        Text('清空')
          .fontSize(12)
          .fontColor($r('app.color.primary_color'))
          .onClick(() => {
            this.onClearAll();
          })
      }
      .width('100%')
      .padding({ left: 12, right: 12, top: 8, bottom: 8 })

      List() {
        ForEach(this.history, (item: SearchHistoryDTO) => {
          ListItem() {
            Row() {
              Text(item.关键词)
                .fontSize(14)
                .layoutWeight(1)
              Text('删除')
                .fontSize(12)
                .fontColor($r('app.color.error_color'))
                .onClick(() => {
                  this.onDeleteItem(item.记录标识);
                })
            }
            .width('100%')
            .height(44)
            .padding({ left: 12, right: 12 })
            .onClick(() => {
              this.onHistoryClick(item.关键词);
            })
          }
        }, (item: SearchHistoryDTO) => item.记录标识)
      }
      .width('100%')
      .layoutWeight(1)
    }
    .width('100%')
  }
}