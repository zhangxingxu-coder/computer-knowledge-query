import { RouterUtil, RouteName } from '../router/RouterConfig';
import { ContentAdminForm } from '../components/ContentAdminForm';
import { ValidationHint } from '../components/ValidationHint';
import { EmptyState } from '../components/EmptyState';
import { ContentAdminViewModel } from '../viewmodels/ContentAdminViewModel';

/**
 * 知识点录入/编辑页
 * RichTextEditor 富文本（MFR-06.1）
 * ImageUploader 图片上传（MFR-06.2）
 * ContentAdminForm 触屏适配（MFR-06.3）
 * ValidationHint 字段校验（FR-06.4）
 * 调用 API-20 POST /api/v1/admin/knowledge-points、API-21 PUT /api/v1/admin/knowledge-points/{knowledgePointId}
 */
@Entry
@Component
export struct KnowledgePointEditPage {
  @State vm: ContentAdminViewModel = new ContentAdminViewModel();
  @State title: string = '';
  @State domainId: string = '';
  @State content: string = '';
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
        Text('知识点录入')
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
        ContentAdminForm({
          title: this.title,
          domainId: this.domainId,
          content: this.content,
          status: this.status,
          validationErrors: this.vm.validationErrors,
          onTitleChange: (v: string) => {
            this.title = v;
            this.vm.updateFormField('title', v);
          },
          onDomainIdChange: (v: string) => {
            this.domainId = v;
            this.vm.updateFormField('domainId', v);
          },
          onContentChange: (html: string) => {
            this.content = html;
            this.vm.updateFormField('content', html);
          },
          onStatusChange: (v: string) => {
            this.status = v;
            this.vm.updateFormField('status', v);
          },
          onImagePicked: (uri: string) => {
            // 图片插入正文
            this.content = this.content + `\n<img src="${uri}" />`;
          },
          onSubmit: () => {
            this.vm.createKnowledgePoint().then(() => {
              if (this.vm.success !== null) {
                RouterUtil.pop();
              }
            });
          }
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }
}