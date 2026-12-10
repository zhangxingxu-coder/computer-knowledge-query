#!/bin/bash
# =============================================================
# 计算机知识查询软件 — 安卓 APK 一键构建脚本
# 
# 此脚本在 Linux/macOS 机器上运行，自动：
#   1. 检测/下载 JDK 17
#   2. 检测/下载 Android SDK (platform 34 + build-tools)
#   3. 使用 Gradle wrapper 构建 Release APK
#
# 使用方式：
#   cd android
#   chmod +x build-apk.sh
#   ./build-apk.sh
#
# 输出：
#   app/build/outputs/apk/release/app-release.apk
# =============================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

BUILD_DIR="$SCRIPT_DIR/.build-tools"
APK_OUTPUT="$SCRIPT_DIR/app/build/outputs/apk/release/app-release.apk"

echo "============================================================"
echo " 计算机知识查询软件 — 安卓 APK 构建"
echo "============================================================"
echo ""

# ---------- 1. 检查/安装 JDK 17 ----------
check_java() {
    if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
        JAVA_CMD="$JAVA_HOME/bin/java"
    else
        JAVA_CMD="$(which java 2>/dev/null || echo '')"
    fi
    if [ -n "$JAVA_CMD" ] && [ -x "$JAVA_CMD" ]; then
        JAVA_VERSION=$("$JAVA_CMD" -version 2>&1 | head -1 | grep -oP 'version "\K[0-9]+' || echo '0')
        if [ "$JAVA_VERSION" -ge 17 ] 2>/dev/null; then
            echo "✅ 已检测到 Java $JAVA_VERSION"
            return 0
        fi
    fi
    return 1
}

if ! check_java; then
    echo "📥 正在下载 JDK 17..."
    mkdir -p "$BUILD_DIR/jdk"
    OS="$(uname -s | tr '[:upper:]' '[:lower:]')"
    ARCH="$(uname -m)"
    case "$ARCH" in
        x86_64|amd64) JDK_ARCH="x64" ;;
        aarch64|arm64) JDK_ARCH="aarch64" ;;
        *) echo "❌ 不支持的架构: $ARCH"; exit 1 ;;
    esac
    JDK_URL="https://api.adoptium.net/v3/binary/latest/17/ga/${OS}/${ARCH}/jdk/hotspot/normal/eclipse?project=jdk"
    wget -qO "$BUILD_DIR/jdk.tar.gz" "$JDK_URL"
    tar -xzf "$BUILD_DIR/jdk.tar.gz" -C "$BUILD_DIR/jdk" --strip-components=1
    rm "$BUILD_DIR/jdk.tar.gz"
    export JAVA_HOME="$BUILD_DIR/jdk"
    export PATH="$JAVA_HOME/bin:$PATH"
    echo "✅ JDK 17 安装完成"
fi

# ---------- 2. 检查/安装 Android SDK ----------
check_sdk() {
    if [ -n "$ANDROID_HOME" ] && [ -d "$ANDROID_HOME/platforms/android-34" ]; then
        return 0
    fi
    if [ -n "$ANDROID_SDK_ROOT" ] && [ -d "$ANDROID_SDK_ROOT/platforms/android-34" ]; then
        export ANDROID_HOME="$ANDROID_SDK_ROOT"
        return 0
    fi
    if [ -d "$BUILD_DIR/sdk/platforms/android-34" ]; then
        export ANDROID_HOME="$BUILD_DIR/sdk"
        return 0
    fi
    return 1
}

if ! check_sdk; then
    echo "📥 正在下载 Android SDK 命令行工具..."
    mkdir -p "$BUILD_DIR/sdk/cmdline-tools"
    SDK_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
    if [ "$(uname -s)" = "Darwin" ]; then
        SDK_URL="https://dl.google.com/android/repository/commandlinetools-mac-11076708_latest.zip"
    fi
    wget -qO "$BUILD_DIR/cmdline-tools.zip" "$SDK_URL"
    unzip -q "$BUILD_DIR/cmdline-tools.zip" -d "$BUILD_DIR/sdk/cmdline-tools"
    mv "$BUILD_DIR/sdk/cmdline-tools/cmdline-tools" "$BUILD_DIR/sdk/cmdline-tools/latest" 2>/dev/null || true
    rm "$BUILD_DIR/cmdline-tools.zip"
    export ANDROID_HOME="$BUILD_DIR/sdk"
    export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
    echo "✅ Android SDK 命令行工具安装完成"
    echo "📥 正在安装 SDK Platform 34 和 Build-Tools..."
    yes | sdkmanager --licenses > /dev/null 2>&1 || true
    sdkmanager "platforms;android-34" "build-tools;34.0.0" "platform-tools" 2>&1 | grep -v "Installed\|License" || true
    echo "✅ SDK Platform 34 安装完成"
fi

# 创建 local.properties
if [ ! -f "local.properties" ]; then
    echo "sdk.dir=$ANDROID_HOME" > local.properties
fi

# ---------- 3. 构建 APK ----------
echo ""
echo "============================================================"
echo " 开始构建 Release APK..."
echo "============================================================"

if [ ! -x "gradlew" ]; then
    chmod +x gradlew
fi

./gradlew assembleRelease --no-daemon

echo ""
echo "============================================================"
echo " 构建完成！"
echo "============================================================"

if [ -f "$APK_OUTPUT" ]; then
    echo "✅ APK 文件：$APK_OUTPUT"
    echo "   文件大小：$(du -h "$APK_OUTPUT" | cut -f1)"
    echo ""
    echo "安装到设备："
    echo "  adb install -r $APK_OUTPUT"
    echo ""
    echo "或直接传输此文件到安卓设备安装。"
else
    echo "❌ 未找到 APK 文件，请检查构建日志。"
    exit 1
fi
