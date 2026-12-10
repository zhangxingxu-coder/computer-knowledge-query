# 安卓 APK 构建指南

## 本机环境限制

当前环境为 HarmonyOS NEXT (aarch64)，**无法执行 Java 二进制文件**（系统安全策略限制）。
因此 APK 无法在本机直接构建，需要在以下任一环境中执行构建：

## 构建方式一：一键脚本（推荐）

在任意 Linux/macOS 机器上执行：

```bash
cd android
chmod +x build-apk.sh
./build-apk.sh
```

脚本会自动：
1. 检测/下载 JDK 17
2. 检测/下载 Android SDK (platform 34 + build-tools)
3. 使用 Gradle wrapper 构建 Release APK

构建产物：`android/app/build/outputs/apk/release/app-release.apk`

## 构建方式二：Docker 构建

在任意有 Docker 的机器上执行：

```bash
# 方式 A：使用 docker-compose
docker compose -f docker-compose.build.yml run --rm build

# 方式 B：直接使用 Dockerfile
docker build -t ckq-android-build -f android/Dockerfile .
docker run --rm -v $(pwd)/apk-output:/output ckq-android-build
```

构建产物：`./apk-output/app-release.apk`

## 构建方式三：Android Studio

1. 安装 Android Studio
2. `File > Open` → 选择 `android/` 目录
3. `Build > Build Bundle(s) / APK(s) > Build APK(s)`
4. 构建产物：`android/app/build/outputs/apk/release/app-release.apk`

## 构建方式四：GitHub Actions

项目已配置 `.github/workflows/build-apk.yml`，推送到 main 分支自动构建。

## 前置要求

| 组件 | 版本 |
|------|------|
| JDK | 17 |
| Android SDK | compileSdk 34 |
| Gradle | 8.5（通过 wrapper 自动下载） |
| Kotlin | 1.9.0 |
| Android Gradle Plugin | 8.2.0 |

## 应用信息

| 属性 | 值 |
|------|-----|
| 包名 | com.ckq.mobile |
| 应用名 | 计算机知识查询 |
| minSdk | 29 |
| targetSdk | 34 |
| versionCode | 1 |
| versionName | 1.0.0 |
