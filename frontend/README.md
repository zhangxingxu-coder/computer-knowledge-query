# 计算机知识查询软件 — 前端

> 技术设计依据：`.codeartsdoer/specs/computer-knowledge-query/design.md`
> 任务清单依据：`.codeartsdoer/specs/computer-knowledge-query/tasks.md`

## 1. 技术栈

严格遵循 design.md 第 2 章选型：

| 类别 | 选型 | 版本 |
|------|------|------|
| 前端框架 | React | 18 |
| 前端语言 | TypeScript | 5（严格模式，禁止 any） |
| 构建工具 | Vite | 5 |
| 包管理 | pnpm | ≥8 |
| UI 组件库 | Ant Design | 5 |
| 状态管理 | Zustand | 4 |
| 路由 | React Router | 6 |
| HTTP 客户端 | Axios | 1 |
| 富文本编辑器 | Quill | 2 |
| 阅读器 | 自研章节渲染器 | — |

## 2. 目录结构

```
frontend/
├── package.json
├── tsconfig.json            # 严格模式配置
├── vite.config.ts           # 构建配置（含 Autoprefixer）
├── .postcssrc.json
├── .browserslistrc          # Babel 目标浏览器（NFR-04.1）
├── index.html
├── src/
│   ├── main.tsx             # 应用入口
│   ├── App.tsx              # 路由 + 全局布局
│   ├── styles/global.css    # 全局样式 + 响应式 + 字号变量
│   ├── types/index.ts       # 全量 API 类型定义（禁止 any）
│   ├── api/
│   │   ├── client.ts        # Axios 封装（拦截器：token + 错误处理）
│   │   ├── domainApi.ts     # 领域知识 API
│   │   ├── courseApi.ts     # 课程 API
│   │   ├── bookApi.ts       # 著作阅读 API
│   │   ├── searchApi.ts     # 搜索 API
│   │   ├── authApi.ts       # 认证 API
│   │   └── adminApi.ts      # 内容管理/用户管理 API
│   ├── components/
│   │   ├── Breadcrumb.tsx       # 面包屑导航
│   │   ├── CatalogTree.tsx      # 可折叠目录树
│   │   ├── SearchBox.tsx        # 搜索框
│   │   ├── FilterPanel.tsx      # 筛选器
│   │   ├── HighlightText.tsx    # <mark> 高亮渲染器
│   │   ├── EmptyState.tsx       # 空状态引导
│   │   ├── FontSizeControl.tsx  # 字号调节控件
│   │   ├── BookReader.tsx       # 自研章节渲染器
│   │   ├── Layout.tsx           # 全局布局（页头/页脚/导航）
│   │   └── Skeleton.tsx         # 骨架屏组件
│   ├── pages/
│   │   ├── HomePage.tsx
│   │   ├── DomainListPage.tsx
│   │   ├── DomainTreePage.tsx
│   │   ├── KnowledgePointDetailPage.tsx
│   │   ├── MajorListPage.tsx
│   │   ├── CourseChapterPage.tsx
│   │   ├── BookListPage.tsx
│   │   ├── BookReaderPage.tsx
│   │   ├── SearchResultPage.tsx
│   │   ├── AdvancedSearchPage.tsx
│   │   ├── LoginPage.tsx
│   │   ├── ContentAdminPage.tsx
│   │   └── UserManagerPage.tsx
│   ├── store/
│   │   ├── sessionStore.ts          # 会话状态（token/用户/角色）
│   │   ├── searchHistoryStore.ts    # 搜索历史（去重/最近 10 条）
│   │   └── readingPreferenceStore.ts # 阅读偏好（字号/进度 localStorage）
│   └── router/index.tsx
└── README.md
```

## 3. 运行与构建

```bash
# 安装依赖
pnpm install

# 开发服务器（代理后端 /api 至 localhost:8080）
pnpm dev

# 类型检查
pnpm typecheck

# 生产构建
pnpm build
```

## 4. 非功能需求（前端部分）

### 4.1 性能（NFR-01，T-032 前端部分）

- **路由懒加载**：`App.tsx` 使用 `React.lazy` + `Suspense` 按需加载页面组件。
- **组件按需加载**：Vite `manualChunks` 拆分 vendor-react / vendor-antd / vendor-utils。
- **骨架屏**：`Skeleton.tsx` 组件在数据加载时展示占位。
- **关键数据接口并行请求**：页面使用 `Promise.all` 并行请求。
- **Nginx gzip 配置建议**（写入 `infra/nginx/nginx.conf`，由集成阶段落地）：

```nginx
# Nginx gzip 压缩（NFR-01.2 页面首屏 ≤3 秒，R-04 大文本传输优化）
gzip on;
gzip_vary on;
gzip_proxied any;
gzip_comp_level 6;
gzip_min_length 1024;
gzip_types
  text/plain
  text/css
  text/xml
  text/javascript
  application/javascript
  application/json
  application/xml
  application/xhtml+xml
  image/svg+xml;
# 大文本（章节正文 10 万字符）必开 gzip
```

### 4.2 兼容性（NFR-04，T-034 前端部分）

- **Babel 转译目标 ES2018**：`tsconfig.json` `target: ES2018`，`vite.config.ts` `build.target: 'es2018'`。
- **Autoprefixer 补全前缀**：`vite.config.ts` 集成 `autoprefixer`，`.browserslistrc` 声明目标浏览器。
- **响应式布局**：`global.css` 使用 Flex/Grid，断点 1366/1440/1920（NFR-04.2）。
- **API 接口版本化**：所有请求路径以 `/api/v1/` 前缀（NFR-04.3）。
- **目标浏览器**：Chrome/Edge/Firefox/Safari 最近 2 大版本（NFR-04.1）。

### 4.3 易用性（NFR-06，T-036）

- **空状态引导**：`EmptyState.tsx` 统一替代空白页，展示引导文案与操作入口（NFR-06.3）。
- **界面操作提示**：关键按钮/控件使用 Ant Design `Tooltip` 提示（NFR-06.2）。
- **查询路径 ≤4 步**：首页→领域（1）→主题（2）→知识点（3），共 3 步；搜索直达知识点 1 步（NFR-06.1）。

## 5. 类型安全约束

- TypeScript 严格模式（`tsconfig.json` `strict: true`）。
- 禁止 `any` 类型（`noImplicitAny: true`）。
- 所有 API 响应定义显式 `interface` 类型（design.md 第 6.3 节）。
- Axios 封装使用泛型类型安全响应。

## 6. API 调用规范

- 所有请求路径以 `/api/v1/` 前缀。
- Axios 拦截器统一注入 `Authorization: Bearer <token>`。
- 错误响应统一处理：401 跳转登录，403 提示无权限，404 提示资源不存在，400/500 展示错误信息。
- 接口清单严格遵循 design.md 第 6.2 节。