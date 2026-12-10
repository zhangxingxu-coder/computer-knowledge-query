import { cryptoFramework } from '@kit.CryptoArchitectureKit';
import { util } from '@kit.ArkTS';
import { Logger } from '../utils/Logger';

const MODULE: string = 'CryptoUtil';

/**
 * 安全加密封装
 * 基于 @ohos.security.cryptoFramework
 * AES 密钥生成、加密/解密
 * NFR-03.3 Token 安全存储
 */
export class CryptoUtil {
  private static readonly AES_KEY_SIZE: number = 256;
  private static readonly AES_ALGORITHM: string = 'AES256';
  private static readonly AES_MODE: string = 'AES256|GCM';

  /**
   * 生成 AES 密钥
   */
  static async generateKey(): Promise<cryptoFramework.SymKey> {
    const generator: cryptoFramework.SymKeyGenerator =
      cryptoFramework.createSymKeyGenerator(CryptoUtil.AES_ALGORITHM);
    const key: cryptoFramework.SymKey = await generator.generateSymKey();
    Logger.info(MODULE, 'AES key generated');
    return key;
  }

  /**
   * 导出密钥材料为十六进制字符串（用于持久化到 preferences）
   * S.STO.01 修复：密钥材料持久化，重启后恢复，避免重新生成导致已加密 Token 无法解密
   */
  static exportKeyHex(key: cryptoFramework.SymKey): string {
    const encoded: cryptoFramework.DataBlob = key.getEncoded();
    return CryptoUtil.uint8ToHex(encoded.data);
  }

  /**
   * 从十六进制字符串导入密钥（重启后从 preferences 恢复）
   * S.STO.01 修复：读取已存储的密钥材料恢复 SymKey，而非重新生成
   */
  static async importKeyHex(hex: string): Promise<cryptoFramework.SymKey> {
    const keyBytes: Uint8Array = CryptoUtil.hexToUint8(hex);
    const generator: cryptoFramework.SymKeyGenerator =
      cryptoFramework.createSymKeyGenerator(CryptoUtil.AES_ALGORITHM);
    const key: cryptoFramework.SymKey = await generator.convertKey({ data: keyBytes });
    Logger.info(MODULE, 'AES key imported from persisted material');
    return key;
  }

  private static uint8ToHex(data: Uint8Array): string {
    let hex: string = '';
    for (let i = 0; i < data.length; i++) {
      const byte: string = data[i].toString(16).padStart(2, '0');
      hex += byte;
    }
    return hex;
  }

  private static hexToUint8(hex: string): Uint8Array {
    const length: number = hex.length / 2;
    const data: Uint8Array = new Uint8Array(length);
    for (let i = 0; i < length; i++) {
      data[i] = parseInt(hex.substring(i * 2, i * 2 + 2), 16);
    }
    return data;
  }

  /**
   * AES-GCM 加密
   * @param plaintext 明文
   * @param key 对称密钥
   * @returns 加密数据（Base64 编码的 IV + 密文）
   */
  static async encrypt(plaintext: string, key: cryptoFramework.SymKey): Promise<string> {
    const cipher: cryptoFramework.Cipher = cryptoFramework.createCipher(CryptoUtil.AES_MODE);
    // 生成随机 IV（16 字节）
    const random: cryptoFramework.Random = cryptoFramework.createRandom();
    const ivBlob: cryptoFramework.DataBlob = await random.generateRandom(16);
    const ivData: Uint8Array = ivBlob.data;
    const ivParams: cryptoFramework.IvParamsSpec = {
      algName: 'IvParamsSpec',
      iv: { data: ivData }
    };
    await cipher.init(cryptoFramework.CryptoMode.ENCRYPT_MODE, key, ivParams);
    const encoder: util.TextEncoder = util.TextEncoder.create();
    const data: cryptoFramework.DataBlob = { data: encoder.encodeInto(plaintext) };
    const encrypted: cryptoFramework.DataBlob = await cipher.doFinal(data);
    // 拼接 IV + 密文
    const combined: Uint8Array = new Uint8Array(ivData.length + encrypted.data.length);
    combined.set(ivData, 0);
    combined.set(encrypted.data, ivData.length);
    const base64: string = CryptoUtil.uint8ToBase64(combined);
    Logger.info(MODULE, `AES encrypt success, length=${base64.length}`);
    return base64;
  }

  /**
   * AES-GCM 解密
   * @param ciphertextBase64 Base64 编码的 IV + 密文
   * @param key 对称密钥
   * @returns 明文
   */
  static async decrypt(ciphertextBase64: string, key: cryptoFramework.SymKey): Promise<string> {
    const combined: Uint8Array = CryptoUtil.base64ToUint8(ciphertextBase64);
    // GCM IV 通常为 12 字节
    const ivLength: number = 16;
    const ivData: Uint8Array = combined.slice(0, ivLength);
    const cipherData: Uint8Array = combined.slice(ivLength);

    const ivParams: cryptoFramework.IvParamsSpec = {
      algName: 'IvParamsSpec',
      iv: { data: ivData }
    };

    const cipher: cryptoFramework.Cipher = cryptoFramework.createCipher(CryptoUtil.AES_MODE);
    await cipher.init(cryptoFramework.CryptoMode.DECRYPT_MODE, key, ivParams);
    const input: cryptoFramework.DataBlob = { data: cipherData };
    const decrypted: cryptoFramework.DataBlob = await cipher.doFinal(input);
    const decoder: util.TextDecoder = util.TextDecoder.create();
    const result: string = decoder.decodeToString(decrypted.data);
    Logger.info(MODULE, 'AES decrypt success');
    return result;
  }

  private static uint8ToBase64(data: Uint8Array): string {
    const base64: util.Base64 = new util.Base64();
    return base64.encodeToStringSync(data);
  }

  private static base64ToUint8(base64: string): Uint8Array {
    const base64Helper: util.Base64 = new util.Base64();
    return base64Helper.decodeSync(base64);
  }
}