import { speechRecognizer } from '@kit.CoreSpeechKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { Logger } from '../utils/Logger';

const MODULE: string = 'SpeechRecognizerUtil';

/**
 * 语音识别结果回调
 */
export interface SpeechRecognizerCallback {
  onResult: (text: string) => void;
  onError: (message: string) => void;
}

/**
 * 语音识别封装
 * 基于 @ohos.speech.recognizer
 * 语音转文字，供搜索框语音输入调用
 * MFR-04.1 语音输入搜索
 */
export class SpeechRecognizerUtil {
  private static engine: speechRecognizer.SpeechRecognitionEngine | null = null;
  private static callback: SpeechRecognizerCallback | null = null;
  private static sessionId: string = '';

  /**
   * 启动语音识别
   * @param callback 识别结果回调
   */
  static startListening(callback: SpeechRecognizerCallback): void {
    SpeechRecognizerUtil.callback = callback;
    SpeechRecognizerUtil.sessionId = Date.now().toString();
    try {
      const createParams: speechRecognizer.CreateEngineParams = {
        language: 'zh-CN',
        online: 1
      };

      speechRecognizer.createEngine(createParams, (err: BusinessError, engine: speechRecognizer.SpeechRecognitionEngine) => {
        if (err) {
          Logger.error(MODULE, `createEngine failed: ${err.message}`);
          callback.onError('语音识别引擎创建失败');
          return;
        }
        SpeechRecognizerUtil.engine = engine;

        const setListener: speechRecognizer.RecognitionListener = {
          onStart: (): void => {
            Logger.info(MODULE, 'Recognition started');
          },
          onEvent: (sessionId: string, eventCode: number, eventMessage: string): void => {
            Logger.info(MODULE, `Event: ${eventCode} - ${eventMessage}`);
          },
          onResult: (sessionId: string, result: speechRecognizer.SpeechRecognitionResult): void => {
            Logger.info(MODULE, `Recognition result: ${result.result}`);
            if (SpeechRecognizerUtil.callback !== null) {
              SpeechRecognizerUtil.callback.onResult(result.result);
            }
          },
          onComplete: (): void => {
            Logger.info(MODULE, 'Recognition complete');
          },
          onError: (sessionId: string, errorCode: number, errorMessage: string): void => {
            Logger.error(MODULE, `Recognition error: ${errorCode} - ${errorMessage}`);
            if (SpeechRecognizerUtil.callback !== null) {
              SpeechRecognizerUtil.callback.onError('语音识别失败');
            }
          }
        };

        engine.setListener(setListener);

        const audioParam: speechRecognizer.AudioInfo = {
          audioType: 'pcm',
          sampleRate: 16000,
          soundChannel: 1,
          sampleBit: 16
        };

        const extraParam: Record<string, Object> = {
          'recognitionMode': '0',
          'vadBegin': '2000',
          'vadEnd': '3000'
        };

        const startParams: speechRecognizer.StartParams = {
          sessionId: SpeechRecognizerUtil.sessionId,
          audioInfo: audioParam,
          extraParams: extraParam
        };

        engine.startListening(startParams);
        Logger.info(MODULE, 'Speech recognition started');
      });
    } catch (err) {
      const error: BusinessError = err as BusinessError;
      Logger.error(MODULE, `startListening error: ${error.message}`);
      callback.onError('语音识别启动失败');
    }
  }

  /**
   * 停止语音识别
   */
  static stopListening(): void {
    if (SpeechRecognizerUtil.engine !== null) {
      SpeechRecognizerUtil.engine.finish(SpeechRecognizerUtil.sessionId);
      Logger.info(MODULE, 'Speech recognition stopped');
    }
  }
}