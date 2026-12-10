import { KnowledgePointCreateDTO } from '../models/KnowledgePointCreateDTO';
import { ValidationHint } from './ValidationHint';
import { RichTextEditor } from './RichTextEditor';
import { ImageUploader } from './ImageUploader';

/**
 * 内容管理表单组件
 * 触屏适配表单，控件 ≥44×44 vp（MFR-06.3）
 */
@ComponentV2
export struct ContentAdminForm {
  @Param title: string = '';
  @Param domainId: string = '';
  @Param content: string = '';
  @Param status: string = '上架';
  @Param validationErrors: string[] = [];
  @Event onTitleChange: (v: string) => void = () => {};
  @Event onDomainIdChange: (v: string) => void = () => {};
  @Event onContentChange: (html: string) => void = () => {};
  @Event onStatusChange: (v: string) => void = () => {};
  @Event onImagePicked: (uri: string) => void = () => {};
  @Event onSubmit: () => void = () => {};

  build() {
    Scroll() {
      Column() {
        // 标题
        Text('知识点标题')
          .fontSize(14)
          .fontColor($r('app.color.text_primary'))
          .width('100%')
        TextInput({ text: this.title, placeholder: '请输入知识点标题' })
          .height(44)
          .width('100%')
          .onChange((v: string) => {
            this.onTitleChange(v);
          })
        ValidationHint({ field: '标题', errors: this.validationErrors })

        // 领域标识
        Text('领域标识')
          .fontSize(14)
          .fontColor($r('app.color.text_primary'))
          .width('100%')
          .margin({ top: 12 })
        TextInput({ text: this.domainId, placeholder: '请输入领域标识' })
          .height(44)
          .width('100%')
          .onChange((v: string) => {
            this.onDomainIdChange(v);
          })
        ValidationHint({ field: '领域标识', errors: this.validationErrors })

        // 富文本编辑器
        Text('知识内容正文')
          .fontSize(14)
          .fontColor($r('app.color.text_primary'))
          .width('100%')
          .margin({ top: 12 })
        RichTextEditor({
          content: this.content,
          onContentChange: (html: string) => {
            this.onContentChange(html);
          }
        })
        ValidationHint({ field: '知识内容正文', errors: this.validationErrors })

        // 图片上传
        Text('图片上传')
          .fontSize(14)
          .fontColor($r('app.color.text_primary'))
          .width('100%')
          .margin({ top: 12 })
        ImageUploader({
          onImagePicked: (uri: string) => {
            this.onImagePicked(uri);
          }
        })

        // 上下架状态
        Text('上架状态')
          .fontSize(14)
          .fontColor($r('app.color.text_primary'))
          .width('100%')
          .margin({ top: 12 })
        Row() {
          Text('上架')
            .fontSize(14)
            .fontColor(this.status === '上架' ? Color.White : $r('app.color.text_primary'))
            .backgroundColor(this.status === '上架' ? $r('app.color.primary_color') : Color.Transparent)
            .padding({ left: 16, right: 16, top: 8, bottom: 8 })
            .borderRadius(16)
            .onClick(() => {
              this.onStatusChange('上架');
            })
          Text('下架')
            .fontSize(14)
            .fontColor(this.status === '下架' ? Color.White : $r('app.color.text_primary'))
            .backgroundColor(this.status === '下架' ? $r('app.color.primary_color') : Color.Transparent)
            .padding({ left: 16, right: 16, top: 8, bottom: 8 })
            .borderRadius(16)
            .margin({ left: 8 })
            .onClick(() => {
              this.onStatusChange('下架');
            })
        }
        .width('100%')
        .height(44)

        // 提交按钮
        Button('保存')
          .width('100%')
          .height(44)
          .margin({ top: 24 })
          .onClick(() => {
            this.onSubmit();
          })
      }
      .width('100%')
      .padding(16)
    }
    .width('100%')
    .layoutWeight(1)
  }
}