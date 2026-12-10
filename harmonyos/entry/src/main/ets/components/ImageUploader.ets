import { ImagePickerUtil, ImagePickResult } from '../platform/ImagePickerUtil';

/**
 * 图片上传器组件
 * 相册选择/拍照上传（MFR-06.2）
 */
@ComponentV2
export struct ImageUploader {
  @Param imageUri: string = '';
  @Event onImagePicked: (uri: string) => void = () => {};

  build() {
    Column() {
      if (this.imageUri.length > 0) {
        Image(this.imageUri)
          .width('100%')
          .height(200)
          .objectFit(ImageFit.Contain)
          .borderRadius(8)
      } else {
        Column() {
          Text('📷')
            .fontSize(32)
          Text('点击上传图片')
            .fontSize(12)
            .fontColor($r('app.color.text_secondary'))
            .margin({ top: 8 })
        }
        .width('100%')
        .height(200)
        .justifyContent(FlexAlign.Center)
        .backgroundColor($r('app.color.app_background'))
        .borderRadius(8)
      }

      Row() {
        Button('相册选择')
          .height(44)
          .layoutWeight(1)
          .onClick(async () => {
            const result: ImagePickResult | null = await ImagePickerUtil.pickFromAlbum();
            if (result !== null) {
              this.onImagePicked(result.uri);
            }
          })
        Button('拍照')
          .height(44)
          .layoutWeight(1)
          .margin({ left: 8 })
          .onClick(async () => {
            const result: ImagePickResult | null = await ImagePickerUtil.takePhoto();
            if (result !== null) {
              this.onImagePicked(result.uri);
            }
          })
      }
      .width('100%')
      .margin({ top: 8 })
    }
    .width('100%')
  }
}