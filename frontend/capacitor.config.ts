import type { CapacitorConfig } from '@capacitor/cli'

/**
 * 计算机知识查询软件 — Capacitor 配置
 *
 * PWA + Capacitor 跨端方案：
 * - 同一套 React 前端代码，PWA 模式运行于鸿蒙 7 浏览器
 * - Capacitor 打包为安卓 APK，运行于安卓手机
 * - 后端 Spring Boot 完全复用（29 个 /api/v1/ REST 接口零改动）
 */
const config: CapacitorConfig = {
  appId: 'com.ckq.mobile',
  appName: '计算机知识查询',
  webDir: 'dist',
  bundledWebRuntime: false,
  npmClient: 'pnpm',
  plugins: {
    SplashScreen: {
      launchShowDuration: 2000,
      backgroundColor: '#f5f5f5',
      androidScale: 'CENTER_CROP',
    },
  },
  android: {
    overrideVersionCode: 1,
  },
}

export default config