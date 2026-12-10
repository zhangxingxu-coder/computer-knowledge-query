# =============================================================
# 计算机知识查询软件 — 安卓 APK 构建镜像
# 基于 Ubuntu 24.04 + JDK 17 + Android SDK + Gradle
# 使用方式：
#   docker build -t ckq-android-build -f android/Dockerfile .
#   docker run --rm -v $(pwd)/apk-output:/output ckq-android-build
# =============================================================

FROM ubuntu:24.04

ENV DEBIAN_FRONTEND=noninteractive \
    JAVA_HOME=/opt/jdk-17 \
    ANDROID_HOME=/opt/android-sdk \
    PATH=/opt/jdk-17/bin:/opt/android-sdk/cmdline-tools/latest/bin:/opt/android-sdk/platform-tools:/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin

# 安装依赖
RUN apt-get update && apt-get install -y --no-install-recommends \
    wget curl unzip zip git openssh-client \
    libc6-dev libstdc++6 \
    && rm -rf /var/lib/apt/lists/*

# 安装 JDK 17 (aarch64 或 x86_64 自动适配)
RUN mkdir -p /opt/jdk-17 && \
    ARCH=$(uname -m) && \
    if [ "$ARCH" = "aarch64" ]; then \
        JDK_URL="https://api.adoptium.net/v3/binary/latest/17/ga/linux/aarch64/jdk/hotspot/normal/eclipse?project=jdk"; \
    else \
        JDK_URL="https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse?project=jdk"; \
    fi && \
    wget -qO /tmp/jdk.tar.gz "$JDK_URL" && \
    tar -xzf /tmp/jdk.tar.gz -C /opt/jdk-17 --strip-components=1 && \
    rm /tmp/jdk.tar.gz

# 安装 Android SDK 命令行工具
RUN mkdir -p /opt/android-sdk/cmdline-tools && \
    ARCH=$(uname -m) && \
    if [ "$ARCH" = "aarch64" ]; then \
        SDK_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"; \
    else \
        SDK_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"; \
    fi && \
    wget -qO /tmp/cmdline-tools.zip "$SDK_URL" && \
    unzip -q /tmp/cmdline-tools.zip -d /opt/android-sdk/cmdline-tools && \
    mv /opt/android-sdk/cmdline-tools/cmdline-tools /opt/android-sdk/cmdline-tools/latest && \
    rm /tmp/cmdline-tools.zip

# 安装 Android SDK 平台 34 和构建工具
RUN yes | sdkmanager --licenses > /dev/null 2>&1 && \
    sdkmanager "platforms;android-34" "build-tools;34.0.0" "platform-tools" > /dev/null 2>&1 && \
    rm -rf /opt/android-sdk/cmdline-tools/latest/.temp

# 设置工作目录
WORKDIR /workspace

# 复制项目并构建
COPY android/ /workspace/

# 创建 local.properties
RUN echo "sdk.dir=/opt/android-sdk" > /workspace/local.properties

# 构建 Release APK
RUN ./gradlew assembleRelease --no-daemon

# 输出 APK 到 /output
RUN mkdir -p /output && \
    cp /workspace/app/build/outputs/apk/release/app-release.apk /output/ 2>/dev/null || \
    cp /workspace/app/build/outputs/apk/release/*.apk /output/ 2>/dev/null

# 默认输出命令
CMD ["sh", "-c", "echo 'APK 已构建完成，挂载 /output 目录获取'"]
