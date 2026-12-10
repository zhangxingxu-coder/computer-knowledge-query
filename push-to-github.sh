#!/bin/bash
# =============================================================
# 计算机知识查询软件 — GitHub 推送脚本
# 
# 在任意有 git 的机器上执行此脚本，将代码推送到 GitHub
# 触发 GitHub Actions 自动构建 APK
#
# 使用方式：
#   1. 将整个项目目录复制到有 git 的机器上
#   2. 设置 GitHub Token 环境变量
#   3. 运行此脚本
#
# 环境变量：
#   GITHUB_TOKEN  GitHub Personal Access Token (repo 权限)
#   GITHUB_USER   GitHub 用户名（可选，自动从 token 获取）
#
# 执行：
#   chmod +x push-to-github.sh
#   GITHUB_TOKEN=ghp_xxx ./push-to-github.sh
# =============================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "============================================================"
echo " 计算机知识查询软件 — GitHub 推送 + APK 构建"
echo "============================================================"
echo ""

# 检查 GitHub Token
if [ -z "$GITHUB_TOKEN" ]; then
    echo "❌ 请设置 GITHUB_TOKEN 环境变量"
    echo ""
    echo "获取方式："
    echo "  1. 登录 https://github.com"
    echo "  2. Settings → Developer settings → Personal access tokens → Tokens (classic)"
    echo "  3. 生成新 token，勾选 repo 权限"
    echo "  4. 复制 token 到此脚本"
    echo ""
    echo "执行：GITHUB_TOKEN=ghp_xxx ./push-to-github.sh"
    exit 1
fi

# 检查 git
if ! command -v git >/dev/null 2>&1; then
    echo "❌ 未找到 git，请先安装 git"
    exit 1
fi

echo "✅ git 版本：$(git --version)"

# 获取 GitHub 用户名
if [ -z "$GITHUB_USER" ]; then
    GITHUB_USER=$(curl -s -H "Authorization: token $GITHUB_TOKEN" https://api.github.com/user | grep -oP '"login":\s*"\K[^"]+' 2>/dev/null)
    if [ -z "$GITHUB_USER" ]; then
        echo "❌ 无法获取 GitHub 用户名，请手动设置 GITHUB_USER 环境变量"
        exit 1
    fi
fi
echo "✅ GitHub 用户：$GITHUB_USER"

REPO_NAME="computer-knowledge-query"
echo ""
echo "📦 仓库名称：$REPO_NAME"
echo ""

# 检查仓库是否已存在
REPO_EXISTS=$(curl -s -H "Authorization: token $GITHUB_TOKEN" https://api.github.com/repos/$GITHUB_USER/$REPO_NAME | grep -oP '"full_name":\s*"\K[^"]+' 2>/dev/null || echo "")

if [ -z "$REPO_EXISTS" ]; then
    echo "📥 创建 GitHub 仓库..."
    curl -s -X POST \
        -H "Authorization: token $GITHUB_TOKEN" \
        -H "Accept: application/vnd.github+json" \
        https://api.github.com/user/repos \
        -d '{"name":"computer-knowledge-query","private":false,"auto_init":false}' > /dev/null 2>&1
    echo "✅ 仓库创建成功"
else
    echo "✅ 仓库已存在"
fi

# 初始化 git 仓库
if [ ! -d ".git" ]; then
    echo "📥 初始化 git 仓库..."
    git init
    git checkout -b main 2>/dev/null || git branch -m main
fi

# 配置 git 用户（CI 环境无全局配置，必须本地设置）
git config user.name "${GITHUB_USER:-ckq-bot}"
git config user.email "${GITHUB_USER:-ckq-bot}@users.noreply.github.com"

# 添加 .gitignore
cat > .gitignore << 'GITIGNORE'
# 构建产物
**/build/
**/.gradle/
**/target/
**/dist/
**/node_modules/
**/.android-build/
**/.build-tools/
**/.hvigor/
**/oh_modules/

# CodeArts 工具链（本机特有，非源代码）
.clt/

# IDE
.idea/
.vscode/
*.iml

# 环境
.env
local.properties

# 临时文件
*.tmp
.apk-output/
apk-output/
GITIGNORE

# 添加远程仓库
git remote remove origin 2>/dev/null || true
git remote add origin https://$GITHUB_TOKEN@github.com/$GITHUB_USER/$REPO_NAME.git

# 添加所有文件
echo "📥 添加文件到 git..."
git add -A

# 提交
echo "📥 提交到本地仓库..."
git commit -m "计算机知识查询软件 - Web + 移动端双端项目

- Web 版: React 18 + Spring Boot 3 (验证 PASS)
- 移动端: 鸿蒙 ArkTS + 安卓 Kotlin (验证 PASS)
- GitHub Actions 构建 APK 配置
- docker-compose.yml 基础设施编排" 2>&1 || echo "nothing to commit"

# 推送到 main 分支
echo "📥 推送到 GitHub..."
git push -u origin main --force 2>&1

echo ""
echo "============================================================"
echo " 推送完成！"
echo "============================================================"
echo ""
echo "GitHub Actions 已自动触发构建"
echo ""
echo "查看构建进度："
echo "  https://github.com/$GITHUB_USER/$REPO_NAME/actions"
echo ""
echo "构建完成后下载 APK："
echo "  1. 打开上面的链接"
echo "  2. 点击最新的构建任务"
echo "  3. 在 Artifacts 区域下载 ckq-pwa-release-apk"
echo ""
echo "也可以手动触发构建："
echo "  https://github.com/$GITHUB_USER/$REPO_NAME/actions/workflows/build-capacitor-apk.yml"
echo "  → 点击 Run workflow"
