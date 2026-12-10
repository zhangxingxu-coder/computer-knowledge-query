import { SpeechRecognizerUtil } from '../platform/SpeechRecognizerUtil';

/**
 * 搜索框组件（含语音输入按钮）
 * 关键词输入 + 语音输入按钮（MFR-04.1）
 */
@ComponentV2
export struct SearchBar {
  @Param keyword: string = '';
  @Event onKeywordChange: (value: string) => void = () => {};
  @Event onSearch: () => void = () => {};
  @Event onVoiceInput: () => void = () => {};

  private isListening: boolean = false;

  build() {
    Row() {
      TextInput({ text: this.keyword, placeholder: '请输入搜索关键词' })
        .layoutWeight(1)
        .height(44)
        .onChange((value: string) => {
          this.onKeywordChange(value);
        })
        .onSubmit(() => {
          this.onSearch();
        })

      Button() {
        Text(this.isListening ? '🔴' : '🎤')
          .fontSize(18)
      }
      .width(44)
      .height(44)
      .margin({ left: 8 })
      .onClick(() => {
        this.onVoiceInput();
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