# 计算机知识查询软件 — PWA + Capacitor 构建指南

## 方案概述

本方案将现有 React 前端改造为 PWA（Progressive Web App），并通过 Capacitor 打包为安卓 APK。

- **鸿蒙 7 手机**：通过浏览器访问 PWA 网址，添加到桌面使用（鸿蒙 7 不支持 APK 格式）
- **安卓手机**：安装 Capacitor 打包的 APK 文件
- **后端**：Spring Boot 完全复用，29 个 `/api/v1/` REST 接口零改动

## 本机构建限制

本机（HarmonyOS NEXT，HongMeng Kernel）**无法执行任何下载的二进制文件**（SELinux `codearts_hap` 域限制），因此：
- 无 Node.js / Java / Gradle / Android SDK 可用
- **无法在本机构建 APK**
- 所有代码和配置文件已就绪，需在外部机器或 GitHub Actions 上构建

## 构建方式

### 方式一：GitHub Actions（推荐）

1. 在有 git 的机器上执行 `push-to-github.sh` 推送代码到 GitHub
2. 推送 main 分支自动触发 `.github/workflows/build-capacitor-apk.yml`
3. 在 GitHub Actions 页面下载 artifact `ckq-pwa-release-apk`
4. 得到 `app-release.apk`，传输到安卓手机安装

### 方式二：外部机器本地构建

在任意 Linux/macOS 机器上（需 Node.js 20 + JDK 17 + Android SDK）：

```bash
cd frontend
pnpm install
pnpm build              # 构建 PWA 产物到 dist/
npx cap init            # 初始化 Capacitor（已预配置可跳过）
npx cap add android     # 添加安卓平台
npx cap sync            # 同步 web 产物到安卓工程
npx cap build android --release   # 构建 Release APK
```

产物路径：`frontend/android/app/build/outputs/apk/release/app-release.apk`

## PWA 访问（鸿蒙 7）

鸿蒙 7 手机通过浏览器访问部署后的前端网址，浏览器会提示"添加到主屏幕"，点击即可安装 PWA 到桌面。

PWA 特性：
- 离线可用（service worker 缓存 app shell）
- 全屏独立运行（display: standalone）
- 主题色 #1677ff
- 桌面图标

## 文件清单

| 文件 | 说明 |
|------|------|
| `frontend/public/manifest.json` | PWA manifest |
| `frontend/public/manifest.webmanifest` | PWA manifest（标准文件名） |
| `frontend/public/icon.svg` | PWA 图标 |
| `frontend/public/sw.js` | Service Worker（离线缓存） |
| `frontend/index.html` | 入口（已添加 PWA 元标签） |
| `frontend/vite.config.ts` | 已集成 vite-plugin-pwa |
| `frontend/package.json` | 已添加 PWA + Capacitor 依赖 |
| `frontend/capacitor.config.ts` | Capacitor 配置 |
| `.github/workflows/build-capacitor-apk.yml` | CI 构建工作流 |