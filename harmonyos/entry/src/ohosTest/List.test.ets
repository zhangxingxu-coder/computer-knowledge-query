import { describe, it, expect } from '@ohos/hypium';
import preferencesUtilTest from './PreferencesUtil.test';
import tokenSecureStoreTest from './TokenSecureStore.test';
import httpUtilTest from './HttpUtil.test';
import integrationTest from './Integration.test';

/**
 * hypium ohosTest 入口（HM-T-047~048）
 * 汇总所有 ohosTest 目录下的测试函数（设备侧测试）
 */
export default function testsuite(): void {
  describe('MobileAppDeviceTestSuite', () => {
    preferencesUtilTest();
    tokenSecureStoreTest();
    httpUtilTest();
    integrationTest();
  });
}