/**
 * 课程内搜索框组件
 * 课程范围内检索输入（FR-02.4）
 */
@ComponentV2
export struct CourseSearchBar {
  @Param keyword: string = '';
  @Event onKeywordChange: (v: string) => void = () => {};
  @Event onSearch: () => void = () => {};

  build() {
    Row() {
      TextInput({ text: this.keyword, placeholder: '在课程内搜索' })
        .layoutWeight(1)
        .height(44)
        .onChange((v: string) => {
          this.onKeywordChange(v);
        })
        .onSubmit(() => {
          this.onSearch();
        })
      Button('搜索')
        .height(44)
        .margin({ left: 8 })
        .onClick(() => {
          this.onSearch();
        })
    }
    .width('100%')
    .padding({ left: 12, right: 12, top: 8, bottom: 8 })
  }
}