import { picker } from '@kit.CoreFileKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { Logger } from '../utils/Logger';

const MODULE: string = 'ImagePickerUtil';

/**
 * 图片选择结果
 */
export interface ImagePickResult {
  /** 图片文件 URI */
  uri: string;
  /** 文件名 */
  fileName: string;
}

/**
 * 图片选择封装
 * 基于 @ohos.file.picker 相册选择/拍照
 * MFR-06.2 图片上传移动端适配
 */
export class ImagePickerUtil {
  /**
   * 从相册选择图片
   */
  static async pickFromAlbum(): Promise<ImagePickResult | null> {
    try {
      const photoSelectOptions: picker.PhotoSelectOptions = new picker.PhotoSelectOptions();
      photoSelectOptions.MIMEType = picker.PhotoViewMIMETypes.IMAGE_TYPE;
      photoSelectOptions.maxSelectNumber = 1;

      const photoViewPicker: picker.PhotoViewPicker = new picker.PhotoViewPicker();
      const result: picker.PhotoSelectResult = await photoViewPicker.select(photoSelectOptions);
      if (result.photoUris.length > 0) {
        const uri: string = result.photoUris[0];
        Logger.info(MODULE, `Image picked: ${uri}`);
        const fileName: string = ImagePickerUtil.extractFileName(uri);
        return { uri: uri, fileName: fileName };
      }
      return null;
    } catch (err) {
      const error: BusinessError = err as BusinessError;
      Logger.error(MODULE, `pickFromAlbum failed: ${error.message}`);
      return null;
    }
  }

  /**
   * 拍照获取图片
   */
  static async takePhoto(): Promise<ImagePickResult | null> {
    try {
      const cameraSelectOptions: picker.PhotoSelectOptions = new picker.PhotoSelectOptions();
      cameraSelectOptions.MIMEType = picker.PhotoViewMIMETypes.IMAGE_TYPE;
      cameraSelectOptions.maxSelectNumber = 1;

      const photoViewPicker: picker.PhotoViewPicker = new picker.PhotoViewPicker();
      const result: picker.PhotoSelectResult = await photoViewPicker.select(cameraSelectOptions);
      if (result.photoUris.length > 0) {
        const uri: string = result.photoUris[0];
        Logger.info(MODULE, `Photo taken: ${uri}`);
        const fileName: string = ImagePickerUtil.extractFileName(uri);
        return { uri: uri, fileName: fileName };
      }
      return null;
    } catch (err) {
      const error: BusinessError = err as BusinessError;
      Logger.error(MODULE, `takePhoto failed: ${error.message}`);
      return null;
    }
  }

  private static extractFileName(uri: string): string {
    const parts: string[] = uri.split('/');
    if (parts.length > 0) {
      return parts[parts.length - 1];
    }
    return 'image';
  }
}