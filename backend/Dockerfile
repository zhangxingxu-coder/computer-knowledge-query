# =============================================================
# 计算机知识查询软件 — 后端 Dockerfile
# Spring Boot 3.2.5 / Java 17 / Maven
# 多阶段构建：Maven 编译 → JRE 运行
# =============================================================

# ---------- 阶段 1：构建 ----------
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

# 先复制 pom.xml 以利用 Docker 缓存依赖层
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源码并编译
COPY src ./src
RUN mvn package -DskipTests -B

# ---------- 阶段 2：运行 ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# 复制构建产物
COPY --from=builder /build/target/*.jar /app/backend.jar

# 暴露端口
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "/app/backend.jar"]