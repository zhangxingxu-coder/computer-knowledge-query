# 计算机知识查询软件 — 复审报告（第二轮）

> 验证工程师（team-result-verifier）代码审查式复审
> 复审日期：2026-11-29
> 复审场景：other（通用验证）— 复审上一轮 6 个未通过项
> 验证方式：代码审查（环境无 Java/Maven/Node.js/pnpm/tsc，测试无法实际执行）
> 上一轮报告：`.resultverify/verification_report.md`（结论 FAIL，6 个未通过项）

---

## 0. 执行流程与验证方法

- **执行流程**：针对上一轮 6 个未通过项逐条代码审查修复状态；同时复核上一轮已通过项未被破坏。
- **验证方法**：
  - 修复确认：读取修复涉及源文件，对照"修复预期"与"验证方法"逐条核对。
  - 回归检测：对每个修复项，主动寻找"类型/接口变更后未同步更新的使用处"（adversarial probe）。
  - 已通过项复核：读取相关源文件确认上一轮已通过项未被破坏。
- **最终判定**：严格二元判定。6 个未通过项中任一未完全修复 → **未通过（FAIL）**。

---

## 1. 六个未通过项修复确认

### 1.1 G.RUL.04（High）— 前端 BookDTO 类型不匹配 — ❌ 未完全修复（回归缺陷）

| 检查点 | 预期 | 实际 | 结果 |
|--------|------|------|------|
| `types/index.ts:168-169` BookDTO 字段类型 | `string`（单值） | `领域分类标识: string` / `领域分类名称: string` | ✅ |
| `BookListPage.tsx:103` 筛选逻辑 | `===` 非 `.includes()` | `b.领域分类标识 === selectedDomain` | ✅ |
| `BookReaderPage.tsx:279` 领域分类渲染 | 不用 `.map()` | `<Text>{bookDetail?.著作信息.领域分类名称}</Text>` 直接渲染 | ✅ |
| 后端 `BookDTO.java:21-24` | 单值 String | `private String domainId` / `private String domainName` | ✅ |
| **`BookListPage.tsx:52` BookCard 领域分类渲染** | 类型改 `string` 后须同步更新 | **`book.领域分类名称.map((name) => ...)`** 仍对 `string` 调用 `.map()` | ❌ |

**缺陷证据**：
- `frontend/src/types/index.ts:169` 定义 `领域分类名称: string`（单值）。
- `frontend/src/pages/BookListPage.tsx:52` 代码：
  ```tsx
  {book.领域分类名称.map((name) => (
    <Tag key={name} color="blue" style={{ fontSize: 11 }}>{name}</Tag>
  ))}
  ```
- `string` 类型无 `.map()` 方法（`map` 仅存在于 `Array.prototype`）。
- **后果**：TypeScript 编译期报错 `TS2339: Property 'map' does not exist on type 'string'`；运行时报错 `TypeError: book.领域分类名称.map is not a function`。

**根因**：本轮修复将 `领域分类名称` 从 `string[]` 改为 `string`，同步修正了筛选逻辑（:103 `===`）与 BookReaderPage 渲染（:279 直接渲染），但**遗漏了 BookListPage.tsx:52 BookCard 组件内的 `.map()` 调用**。这是类型变更未覆盖全部使用处导致的回归缺陷。

**判定**：❌ 未完全修复。G.RUL.04 仍为 FAIL。

### 1.2 G.RUL.03（High）— searchApi.test.ts 仍导入已删除的 fetchSearchSuggest — ✅ 已修复

| 检查点 | 预期 | 实际 | 结果 |
|--------|------|------|------|
| `searchApi.test.ts:12` import | 无 `fetchSearchSuggest` | `import { search, advancedSearch, fetchSearchHistory } from './searchApi'` | ✅ |
| `searchApi.test.ts` 测试用例 | 无 `GET /search/suggest` | 最后一个测试为 `fetchSearchHistory`（:70-75），无 suggest 测试 | ✅ |
| `searchApi.ts` 导出 | 无 `fetchSearchSuggest` | 导出 `search`/`advancedSearch`/`fetchSearchHistory` | ✅ |

**判定**：✅ 已修复。

### 1.3 G.RUL.12（Low）— log-impl StdOutImpl 仍存在 — ✅ 已修复

| 检查点 | 预期 | 实际 | 结果 |
|--------|------|------|------|
| `application.yml` mybatis-plus.configuration 段 | 无 `log-impl` | :49-50 `configuration: map-underscore-to-camel-case: true`，无 `log-impl` 行 | ✅ |

**判定**：✅ 已修复。

### 1.4 S.INF.02（High）— Redis requirepass 未启用 — ✅ 已修复

| 检查点 | 预期 | 实际 | 结果 |
|--------|------|------|------|
| `redis.conf:11` requirepass | 启用（非注释） | `requirepass ${REDIS_PASSWORD}`（无 `#` 前缀） | ✅ |
| `redis.conf:8` protected-mode | yes | `protected-mode yes` | ✅ |
| `application.yml:27` password | 环境变量注入 | `password: "${REDIS_PASSWORD:}"` | ✅ |

**观察项（非本轮修复范围）**：`redis.conf:5` `bind 0.0.0.0` 仍绑定全网口。本轮"修复预期"仅要求"启用 requirepass"，`bind 0.0.0.0` 不在本轮修复预期内，记为观察项，不构成 FAIL。

**判定**：✅ 已修复。

### 1.5 FR-02 验收7 — CourseSearchService 未设置高亮片段 — ✅ 已修复

| 检查点 | 预期 | 实际 | 结果 |
|--------|------|------|------|
| `CourseSearchService.java` searchIndex | 设置 `setHighlightFragment` | :76 `dto.setHighlightFragment(String.join(" ... ", fragments))`；:79-81 无高亮时回退 `dto.setHighlightFragment(dto.getSummary())` | ✅ |
| `CourseSearchResultDTO.java:22-23` 字段 | 存在 `高亮片段` 字段 | `@JsonProperty("高亮片段") private String highlightFragment`（`@Data` 生成 setter） | ✅ |

**判定**：✅ 已修复。

### 1.6 NFR-03 / NFR-05 — 依赖问题 — ✅ 已修复

| 依赖项 | 前置项 | 前置项状态 | 结果 |
|--------|--------|-----------|------|
| NFR-03 安全 | S.INF.02（项1.4） | ✅ 已修复 | ✅ |
| NFR-05 可维护性 | G.RUL.12（项1.3） | ✅ 已修复 | ✅ |

**判定**：✅ 已修复。

---

## 2. 上一轮已通过项未被破坏确认

| 编号 | 检查项 | 证据 | 结果 |
|------|--------|------|------|
| G.RUL.01 | 21 个 DTO 仍有 @JsonProperty 中文字段名 | `grep @JsonProperty` 命中 22 文件 = 21 个 `com/ckq/dto/` DTO + 1 个 entity(`AuditLog.java`)；21 个 DTO 全部含 @JsonProperty | ✅ |
| G.RUL.02 | schema.sql payload 仍 nullable | `schema.sql:150` `payload TEXT,`（无 NOT NULL） | ✅ |
| G.RUL.05 | application.yml id-type 仍为 input | `application.yml:48` `id-type: input` | ✅ |
| G.RUL.06 | BookChapterCreateDTO 仍有 @Min(1) | `BookChapterCreateDTO.java:20` `@Min(value = 1, message = "章节层级必须≥1")` | ✅ |
| S.XSS.01 | sanitize.ts 仍存在且 3 处应用 | `sanitize.ts` 存在；3 处：`BookReader.tsx:70` `sanitizeHtml(chapter.正文HTML)`、`KnowledgePointDetailPage.tsx:126` `sanitizeHtml(detail.知识内容正文)`、`CourseChapterPage.tsx:117` `sanitizeHtml(node.章节内容)` | ✅ |
| S.XSS.02 | CourseChapterPage 章节 XSS | `CourseChapterPage.tsx:117` `dangerouslySetInnerHTML={{ __html: sanitizeHtml(node.章节内容) }}` | ✅ |
| S.INF.01 | es.yml xpack.security.enabled: true + EsConfig 支持认证 | `es.yml:19` `xpack.security.enabled: true`、`:20` `xpack.security.transport.enabled: true`；`EsConfig.java:73-78` username/password 非空时注入 `BasicCredentialsProvider`(`UsernamePasswordCredentials`) | ✅ |
| S.CORS.01 | SecurityConfig 具体来源 | `SecurityConfig.java:28-29` `addAllowedOriginPattern("http://localhost:5173")`、`addAllowedOriginPattern("http://localhost:8080")`，无通配符 `*` | ✅ |
| S.AUTH.02 | JwtUtil 无硬编码默认值 | `JwtUtil.java:25` `@Value("${jwt.secret:}")` 无硬编码密钥；`application.yml:63` `secret: ${JWT_SECRET:}` 无明文回退 | ✅ |
| S.AUTH.03 | AuthService recordFailure 在 user != null 内 | `AuthService.java:62-66` `if (!credentialValid) { if (user != null) { loginGuardService.recordFailure(username); } ... }` | ✅ |
| S.INFO.01 | GlobalExceptionHandler 固定消息 | `GlobalExceptionHandler.java:91` `ErrorResponse.of("500", "服务器内部错误", null)` 不拼接 `e.getMessage()` | ✅ |
| API 端点 | 29 端点与 design.md 6.2 一致 | controller 层 29 个 `@*Mapping` 全部存在（16 GET + 7 POST + 3 PUT + 3 Patch），与 design.md 6.2 逐条一致；本轮修复未触及 Controller 文件 | ✅ |
| TypeScript strict | 仍合规 | `tsconfig.json` `strict: true`、`noImplicitAny: true`、`noUnusedLocals: true`、`noUncheckedIndexedAccess: true`、`noPropertyAccessFromIndexSignature: true`（`exactOptionalPropertyTypes: false` 为 G.RUL.18 Low 缺口，不影响核心合规） | ✅ |

**结论**：上一轮已通过项全部未被破坏 ✅。

---

## 3. 总体结论

# ❌ 未通过（FAIL）

### 判定依据

6 个未通过项中，5 项已修复（G.RUL.03、G.RUL.12、S.INF.02、FR-02 验收7、NFR-03/NFR-05），但 **G.RUL.04（High）未完全修复**，存在回归缺陷。不满足"100% 通过"的严格二元判定标准。

---

## 4. 未通过项及原因

| 编号 | 严重性 | 状态 | 原因 |
|------|--------|------|------|
| **G.RUL.04** | High | ❌ 未完全修复 | 前端 `types/index.ts:169` `领域分类名称` 已改为 `string`（单值），`BookListPage.tsx:103` 筛选已改为 `===`，`BookReaderPage.tsx:279` 已去 `.map()`，后端 `BookDTO.java` 为单值 String —— 但 **`BookListPage.tsx:52` BookCard 组件仍调用 `book.领域分类名称.map(...)`**。`string` 无 `.map()` 方法，导致 TypeScript 编译错误 `TS2339: Property 'map' does not exist on type 'string'` 及运行时错误 `TypeError: ...map is not a function`。类型从 `string[]` 改为 `string` 后未同步更新此使用处，属修复不完整导致的回归缺陷。 |

### 观察项（非 FAIL）

| 编号 | 项 | 说明 |
|------|----|------|
| S.INF.02 附带 | `redis.conf:5` `bind 0.0.0.0` | 本轮修复预期仅要求"启用 requirepass"（已满足），`bind 0.0.0.0` 不在本轮修复预期内，记为观察项。建议后续轮次评估是否收紧绑定地址。 |

---

## 5. 修复建议

针对 G.RUL.04 未完全修复项，需将 `BookListPage.tsx:52` 的 `.map()` 调用改为单值渲染。当前代码：

```tsx
{book.领域分类名称.map((name) => (
  <Tag key={name} color="blue" style={{ fontSize: 11 }}>{name}</Tag>
))}
```

由于 `领域分类名称` 现为单值 `string`，应改为直接渲染（与 `BookReaderPage.tsx:279` 一致）：

```tsx
{book.领域分类名称 && (
  <Tag color="blue" style={{ fontSize: 11 }}>{book.领域分类名称}</Tag>
)}
```

---

## 6. 报告位置

- 本报告：`/storage/Users/currentUser/IDEProjects/.resultverify/verification_report_r2.md`
- 上一轮报告：`/storage/Users/currentUser/IDEProjects/.resultverify/verification_report.md`
- 场景分类：`/storage/Users/currentUser/IDEProjects/.resultverify/verification_scenario.json`