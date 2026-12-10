import { RouterUtil, RouteName } from '../router/RouterConfig';
import { ImageUploader } from '../components/ImageUploader';
import { EmptyState } from '../components/EmptyState';
import { ContentAdminViewModel } from '../viewmodels/ContentAdminViewModel';

/**
 * 著作录入页
 * 调用 API-23 POST /api/v1/admin/books、API-24 POST /api/v1/admin/books/{bookId}/chapters
 */
@Entry
@Component
export struct BookEditPage {
  @State vm: ContentAdminViewModel = new ContentAdminViewModel();
  @State title: string = '';
  @State author: string = '';
  @State summary: string = '';
  @State domainId: string = '';
  @State status: string = '上架';

  build() {
    Column() {
      // 顶部导航
      Row() {
        Text('←')
          .fontSize(22)
          .onClick(() => {
            RouterUtil.pop();
          })
        Text('著作录入')
          .fontSize(18)
          .fontWeight(FontWeight.Medium)
          .margin({ left: 12 })
      }
      .width('100%')
      .height(56)
      .padding({ left: 16, right: 16 })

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
      } else {
        Scroll() {
          Column() {
            // 书名
            Text('书名')
              .fontSize(14)
              .width('100%')
            TextInput({ text: this.title, placeholder: '请输入书名' })
              .height(44)
              .width('100%')
              .onChange((v: string) => {
                this.title = v;
              })

            // 作者
            Text('作者')
              .fontSize(14)
              .width('100%')
              .margin({ top: 12 })
            TextInput({ text: this.author, placeholder: '请输入作者' })
              .height(44)
              .width('100%')
              .onChange((v: string) => {
                this.author = v;
              })

            // 简介
            Text('简介')
              .fontSize(14)
              .width('100%')
              .margin({ top: 12 })
            TextArea({ text: this.summary, placeholder: '请输入简介' })
              .height(80)
              .width('100%')
              .onChange((v: string) => {
                this.summary = v;
              })

            // 领域标识
            Text('领域标识')
              .fontSize(14)
              .width('100%')
              .margin({ top: 12 })
            TextInput({ text: this.domainId, placeholder: '请输入领域标识' })
              .height(44)
              .width('100%')
              .onChange((v: string) => {
                this.domainId = v;
              })

            // 图片上传
            Text('封面图片')
              .fontSize(14)
              .width('100%')
              .margin({ top: 12 })
            ImageUploader({
              onImagePicked: (uri: string) => {
                // 封面图片处理
              }
            })

            // 状态
            Text('上架状态')
              .fontSize(14)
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
                  this.status = '上架';
                })
              Text('下架')
                .fontSize(14)
                .fontColor(this.status === '下架' ? Color.White : $r('app.color.text_primary'))
                .backgroundColor(this.status === '下架' ? $r('app.color.primary_color') : Color.Transparent)
                .padding({ left: 16, right: 16, top: 8, bottom: 8 })
                .borderRadius(16)
                .margin({ left: 8 })
                .onClick(() => {
                  this.status = '下架';
                })
            }
            .width('100%')
            .height(44)

            // 提交
            Button('保存著作')
              .width('100%')
              .height(44)
              .margin({ top: 24 })
              .onClick(() => {
                this.vm.bookForm = {
                  title: this.title,
                  author: this.author,
                  summary: this.summary,
                  domainId: this.domainId,
                  coverImageId: null,
                  status: this.status
                };
                this.vm.createBook().then(() => {
                  if (this.vm.success !== null) {
                    RouterUtil.pop();
                  }
                });
              })
          }
          .width('100%')
          .padding(16)
        }
        .width('100%')
        .layoutWeight(1)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}