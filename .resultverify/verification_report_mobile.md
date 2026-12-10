# 计算机知识查询软件 移动端原生应用 — 功能验证报告

> 验证工程师（team-result-verifier）代码审查式验证
> 验证日期：2026-11-29
> 验证场景：other（通用验证）— 验证移动端（鸿蒙 ArkTS + 安卓 Kotlin）实现是否满足 spec.md 全部功能/非功能需求、design.md 设计约束，以及代码审查 30 个问题是否正确修复
> 验证方式：代码审查（静态分析）。本环境无 Java/Maven/Node.js/pnpm/tsc，无法编译或执行测试；所有结论基于源代码读取、grep 全代码搜索、对照需求规格逐条核对
> 验证范围：spec.md（FR-01~FR-06 + MFR、NFR-01~NFR-06、29 个 API 接口）、design.md（14 章节设计约束）、report/BuiltinRulesReviewer.json（9 问题）、report/SecurityReviewer.json（21 问题），合计 30 问题（5 High + 14 Medium + 11 Low）

---

## 0. 执行流程与验证方法

- **执行流程**：
  1. 读取 spec.md（759 行）全部功能需求 FR-01~FR-06 + MFR-01~06、非功能需求 NFR-01~06、29 个 API 接口契约
  2. 读取 design.md（2269 行）全部 14 章节设计约束（分层架构、页面/组件清单、数据模型、API 复用、关键流程、非功能实现方案、项目结构）
  3. 读取代码审查报告（Builtin 9 + Security 21 = 30 问题），提取 17 个 High/Medium 待修复项 + 2 个 Medium 观察项 + 11 个 Low 观察项
  4. 探索双端代码结构（鸿蒙 138 文件、安卓 149 文件），对照 design.md §10 项目结构
  5. 逐条验证 17 个 High/Medium 修复（读取修复涉及源文件，核对修复点）
  6. 验证 29 个 API 接口复用（后端 Controller 注解 + 移动端 Repository/Retrofit 接口 + DTO 字段名）
  7. 验证 FR-01~FR-06 功能需求（页面/组件/API 调用/离线缓存/手势/生物识别/截图保护）
  8. 验证 NFR-01~NFR-06 非功能需求
  9. 验证 design.md 设计约束
  10. 执行对抗性探测（adversarial probe）：主动寻找"修复代码存在但底层基础设施缺失导致修复失效""占位值导致功能回归""导航链路断裂"等隐蔽缺陷
- **验证方法**：
  - **修复确认（Oracle check）**：读取修复涉及源文件，对照每个问题的检查点逐条核对
  - **回归检测 / 对抗性探测（Adversarial probe）**：全代码搜索关键调用链，确认修复未被绕过、未引入回归、底层依赖真实存在
  - **API 契约核对**：后端 `@JsonProperty` 中文字段名 ↔ 移动端模型字段名逐字段比对
  - **需求覆盖核对**：spec 每个验收条件 ↔ mobile 实现位置逐条映射
- **最终判定**：严格二元判定。发现任何 Blocker/Critical 级缺陷或 High/Medium 修复未正确完成 → **FAIL**

---

## 1. 执行摘要

| # | verdict | 说明 |
|---|---------|------|
| 1 | **VERDICT: FAIL** | 发现 1 个 Blocker（鸿蒙导航完全失效）+ 1 个 High（安卓 401 自动登出导航缺失）+ 1 个 Medium（安卓证书锁定占位 pin 导致 HTTPS 回归） |

**核心结论**：移动端验证 **未通过**。鸿蒙端存在 Blocker 级架构缺陷——页面导航系统完全失效，导致 FR-01~FR-06 全部多页面流程在鸿蒙端不可用；安卓端 G.RUL.02（401 会话超时自动登出）修复不完整（仅清 Token，未跳转登录页、未更新会话状态），S.NET.01（证书锁定）修复引入回归（占位 pin 会拒绝所有真实 HTTPS 连接）。

---

## 2. 代码审查 30 问题修复状态总览

### 2.1 问题分布

| 严重级 | Builtin | Security | 合计 |
|--------|---------|----------|------|
| High | 3 | 2 | 5 |
| Medium | 3 | 11 | 14 |
| Low | 3 | 8 | 11 |
| **合计** | **9** | **21** | **30** |

### 2.2 修复状态（按任务声明：17 High/Medium 已修复，2 Medium + 11 Low 为观察项）

| 编号 | 严重级 | 端 | 问题 | 验证结论 |
|------|--------|----|------|---------|
| G.RUL.01 | High | HM | 鸿蒙 PATCH 用 POST+X-HTTP-Method-Override 模拟 | ✅ 已修复（`'PATCH' as http.RequestMethod` 直传） |
| G.RUL.02 | High | AND | 安卓 AuthInterceptor 未注入 HttpUtil，401 不触发登出 | ❌ **修复不完整**（注入已加，401 仅清 Token，未跳转登录页、未更新 isLoggedIn） |
| G.RUL.02 | High | HM | 鸿蒙 401 仅清 Token 未跳转登录页 | ⚠️ **结构修复但失效**（clearSession+RouterUtil.replace 已加，但 RouterUtil.setStack 从未调用→replace 是空操作，见 §3.1 B-01） |
| S.STO.01 | High | HM | 鸿蒙 TokenSecureStore 密钥每次重新生成，重启无法解密 Token | ✅ 已修复（密钥材料 hex 持久化，重启 importKeyHex 恢复）；⚠️ 残余观察：密钥明文存 preferences 非 HUKS |
| S.AUTH.01 | High | HM | 鸿蒙 BiometricAuthUtil challenge 硬编码 '12345678' | ✅ 已修复（cryptoFramework.createRandom 16 字节随机 challenge） |
| G.RUL.03 | Medium | HM | pages 用 @Component V1，components 用 @ComponentV2 V2，装饰器不一致 | 📋 观察项（未修复，符合声明） |
| G.RUL.04 | Medium | HM | `return {} as T` 无类型强制转换 | ✅ 已修复（空响应体抛 AppError） |
| G.RUL.05 | Medium | AND | JsonParser.toJson(obj: Any) 用 Any | ✅ 已修复（泛型 `<T> toJson(obj: T)`） |
| S.NET.01 | Medium | AND | 安卓 HttpUtil 未添加 CertificatePinner 证书锁定 | ❌ **修复引入回归**（已加 CertificatePinner 但 pin 为占位值 `sha256/AAAA...=`，会拒绝所有真实证书，见 §3.3 M-01） |
| S.NET.02 | Medium | HM | 鸿蒙 HttpUtil 无证书锁定（可选） | 📋 观察项（未修复，符合声明；design 标注可选） |
| S.PLAT.01 | Medium | AND | AndroidManifest allowBackup=true 备份泄露加密 Token | ✅ 已修复（allowBackup=false） |
| S.PLAT.02 | Medium | AND | build.gradle isMinifyEnabled=false 未启用混淆 | ✅ 已修复（isMinifyEnabled=true, shrinkResources=true） |
| S.PLAT.03 | Medium | HM | ContentAdminPage ScreenshotGuard windowStage:null 截图保护失效 | ✅ 已修复（传 context，内部 window.getLastWindow 获取主窗口） |
| S.AUTH.02 | Medium | AND | LoginPage onAuthenticated 回调空，生物识别登录失效 | ✅ 已修复（onBiometricLogin→authenticate→onSuccess→viewModel.login） |
| S.INPUT.01 | Medium | HM | UserManagerPage 硬编码弱密码 'password123' | ✅ 已修复（用户创建表单 + 密码强度校验） |
| S.API.01 | Medium | AND | ErrorHandler 后端 message 直接展示给用户 | ✅ 已修复（后端 message 仅日志，用户端通用消息） |
| S.API.02 | Medium | HM | ErrorHandler 后端 message 直接展示给用户 | ✅ 已修复（后端 message 仅日志，用户端通用消息） |
| S.AUTH.03 | Medium | HM | 生物识别登录用界面明文密码，空密码传递 | ✅ 已修复（生物识别前检查 username/password 非空） |
| S.LOG.01 | Medium | AND | logging-interceptor 依赖未使用 | ✅ 已修复（build.gradle 已移除 logging-interceptor 依赖） |
| G.RUL.06~08 | Low | HM/AND | HTTP 请求体默认值/领域列表缓存/ErrorResponse details 降级 | 📋 观察项（未修复，符合声明） |
| S.CRY.01~04 | Low | HM/AND | GCM IV 长度/密文长度校验/密钥认证绑定/随机化加密 | 📋 观察项（未修复，符合声明） |
| S.PLAT.04~06 | Low | HM/AND | CAMERA/RECORD_AUDIO/VIBRATE 权限冗余 | 📋 观察项（未修复，符合声明） |
| S.SEC.01 | Low | HM | 日志记录 URL 含查询参数 | 📋 观察项（未修复，符合声明） |

### 2.3 修复统计

| 类别 | 总数 | ✅ 有效修复 | ⚠️ 结构修复但失效 | ❌ 未修复/回归 | 📋 观察项 |
|------|------|------------|------------------|----------------|----------|
| High/Medium 待修复 | 17 | 13 | 1（G.RUL.02 HM） | 2（G.RUL.02 AND, S.NET.01 AND） | — |
| Medium 观察项 | 2 | — | — | — | 2（G.RUL.03, S.NET.02） |
| Low 观察项 | 11 | — | — | — | 11 |
| **合计** | 30 | 13 | 1 | 2 | 13 |

> **关键发现**：17 个 High/Medium 待修复项中，仅 13 个有效修复；1 个（G.RUL.02 鸿蒙端）结构修复但因底层导航基础设施缺失而失效；2 个（G.RUL.02 安卓端、S.NET.01 安卓端）未正确修复。

---

## 3. 对抗性探测（Adversarial Probes）与关键发现

> 本节记录为满足"签发 PASS 前必须至少执行一项对抗性探测"要求而主动运行的破坏性探测。本次共执行 4 项对抗性探测，发现 3 个缺陷。

### 3.1 【BLOCKER】B-01：鸿蒙端页面导航系统完全失效

**探测类型**：基础设施依赖探测（修复代码的底层依赖是否存在）

**探测命令与证据**：
```
# 1. 搜索 RouterUtil.setStack 的调用点
grep -rn "setStack" harmonyos/entry/src/main/ets/
→ 仅 1 处匹配：harmonyos/entry/src/main/ets/router/RouterConfig.ets:66（定义处）
→ 无任何调用点

# 2. 搜索 Navigation 组件
grep -rn "Navigation(" harmonyos/entry/src/main/ets/
→ 无匹配（exit 1）

# 3. 搜索 NavPathStack 创建
grep -rn "new NavPathStack\|NavPathStack()" harmonyos/entry/src/main/ets/
→ 无匹配（exit 1）

# 4. 搜索 router API 使用
grep -rn "pushUrl\|replaceUrl\|@ohos.router\|router\.push\|router\.replace" harmonyos/entry/src/main/ets/
→ 无匹配（仅 RouterUtil import 行）

# 5. EntryAbility 是否初始化路由栈
读取 EntryAbility.ets → onWindowStageCreate 仅 loadContent('pages/HomePage')，未调用 RouterUtil.setStack
```

**缺陷分析**：
- `RouterUtil` 基于 `NavPathStack` 实现（`pushPath`/`replacePath`/`pop`），其 `stack` 字段为 `NavPathStack | null`，初始值 `null`
- `RouterUtil.setStack(stack)` 是唯一设置 `stack` 的方法，但**全代码库无任何调用方**
- 因此 `RouterUtil.stack` 恒为 `null`，所有 `push/pop/replace/popToName/clearAndPush` 方法体首行 `if (RouterUtil.stack !== null)` 判定失败 → **全部为空操作**
- 鸿蒙端未使用 ArkUI `Navigation` 组件 + `NavDestination` 声明式路由，也未使用 `@ohos.router` 命令式路由（`pushUrl`）
- `main_pages.json` 列出 19 个 @Entry 页面，但这些页面只能通过 `router.pushUrl` 加载，而代码从未调用 `router.pushUrl`

**影响范围**：
- **FR-01~FR-06 全部多页面流程在鸿蒙端不可用**：HomePage 的 6 个模块入口卡片（`RouterUtil.push(DOMAIN_LIST/MAJOR_LIST/BOOK_LIST/SEARCH_RESULT/CONTENT_ADMIN/USER_MANAGER)`）全部空操作，用户无法进入任何功能页面
- **MFR-05.3 会话超时自动登出在鸿蒙端失效**：HttpClientService 401 分支调用 `RouterUtil.replace(RouteName.LOGIN)`，但 `replace` 是空操作，用户不会跳转登录页
- **所有页面间跳转（面包屑点击、结果卡片点击、上下架后返回等）全部失效**

**严重级**：Blocker（架构级缺陷，导致鸿蒙端整个应用不可用）

**结论**：❌ FAIL 触发项。此缺陷未被 BuiltinRulesReviewer 和 SecurityReviewer 报告，为本验证新发现。

---

### 3.2 【HIGH】H-01：安卓端 401 会话超时自动登出修复不完整

**探测类型**：调用链完整性探测（修复代码是否真正接入执行路径）

**探测命令与证据**：
```
# 1. 401 拦截器调用链
grep -rn "onUnauthorized\|navigateLogin\|isLoggedIn\|Routes.LOGIN" android/app/src/main/java/
→ HttpUtil.kt:61: authInterceptor.onUnauthorized()  （401 响应拦截调用）
→ AuthInterceptor.kt:20: fun onUnauthorized() { tokenManager.clearToken() }  （仅清 Token）
→ AuthViewModel.kt:96: fun onUnauthorized() { ...; _isLoggedIn.value = false }  （定义但无调用方）
→ LoginPage.kt:55-58: LaunchedEffect(isLoggedIn) { if (isLoggedIn) { routerUtil.popBack() } }  （仅处理 true）
→ RouterUtil.kt:42: fun navigateLogin() = navController.navigate(Routes.LOGIN)  （定义但 401 链未调用）

# 2. AuthViewModel.onUnauthorized 是否有调用方
grep -rn "viewModel.onUnauthorized\|authViewModel.onUnauthorized\|\.onUnauthorized()" android/app/src/main/java/
→ 无调用方（仅 AuthInterceptor.onUnauthorized 被 HttpUtil 调用，二者是不同类的方法）

# 3. 是否有页面监听 isLoggedIn=false 跳转登录
grep -rn "if.*isLoggedIn\|if(!isLoggedIn\|if (isLoggedIn == false" android/app/src/main/java/
→ 仅 LoginPage.kt:55 `if (isLoggedIn)`（处理 true）
→ 无任何 `if (!isLoggedIn)` 跳转登录的逻辑
```

**缺陷分析**：
- 安卓端 401 响应拦截器已添加（HttpUtil.kt:57-64），调用 `authInterceptor.onUnauthorized()` ✅
- 但 `AuthInterceptor.onUnauthorized()` 仅执行 `tokenManager.clearToken()`，注释声称"跳转登录页由 ViewModel 层监听会话状态变化触发"
- `AuthViewModel.onUnauthorized()`（设置 `_isLoggedIn.value = false`）**从未被调用**（是死代码）
- 无任何组件监听 `isLoggedIn` 变为 false → 跳转登录页
- `RouterUtil.navigateLogin()` 存在但 401 链从未调用

**影响范围**：
- MFR-05.3 要求"401 → 自动清除本地 Token 与会话状态，并跳转至登录页"
- 安卓端实际：清除 Token ✅，会话状态未更新 ❌，跳转登录页 ❌
- 用户在会话过期后发起请求，Token 被清除，但界面停留在当前页面，不跳转登录页，用户无感知，后续操作会继续失败

**严重级**：High（G.RUL.02 原为 High，修复不完整）

**结论**：❌ FAIL 触发项。

---

### 3.3 【MEDIUM】M-01：安卓端证书锁定占位 pin 导致 HTTPS 回归

**探测类型**：占位值有效性探测（修复值是否为真实可用值）

**探测命令与证据**：
```
# 1. 读取 CertificatePinner pin 值
读取 HttpUtil.kt:36-38:
  val certificatePinner = CertificatePinner.Builder()
      .add("api.ckq.example.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
      .build()

# 2. 分析 pin 值
echo -n "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=" | sed 's#sha256/##; s#=##' | wc -c
→ 43（即 43 个 'A' 字符 + 1 个 '='，共 44 字符 base64 长度）
→ 该值为全 'A' 占位字符串，非任何真实证书的 sha256 指纹

# 3. 修复建议要求
读取 report/SecurityReviewer.json S.NET.01 fixSuggestion:
  "pin 值应从安全配置或后端证书提取，硬编码到 Config 常量类"
→ 实际实现使用占位值，未提取真实证书指纹
```

**缺陷分析**：
- CertificatePinner 已添加（结构修复 ✅），但 pin 值为 `sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=`（43 个 'A'）
- 该占位值永远不会匹配任何真实服务器证书的 sha256 指纹
- 后果：所有发往 `api.ckq.example.com`（当前 BASE_URL）的 HTTPS 请求都会因证书锁定校验失败而被拒绝 → **所有 HTTPS 请求失败**
- 这是**回归**：修复前无 CertificatePinner，请求可正常完成（系统默认校验）；修复后占位 pin 拒绝所有请求
- 注释承认"占位 pin 值，生产环境须替换"，但占位值直接破坏功能，不应进入代码

**严重级**：Medium（S.NET.01 原为 Medium，修复引入回归）

**结论**：❌ FAIL 触发项。

---

### 3.4 【观察】O-01：鸿蒙端 TokenSecureStore AES 密钥明文存 preferences（非 HUKS）

**探测类型**：安全存储位置探测

**探测命令与证据**：
```
读取 TokenSecureStore.ets:
  const KEY_WRAPPED_KEY: string = 'wrapped_aes_key';
  await PreferencesUtil.putString(KEY_WRAPPED_KEY, keyHex);  // 密钥材料 hex 明文写入 preferences
读取 PreferencesUtil.ets → 基于 @ohos.data.preferences（明文键值存储，非安全区）
```

**分析**：
- S.STO.01 的功能缺陷（密钥每次重新生成→重启无法解密 Token→强制登出）已修复 ✅
- 但密钥材料以 hex 明文存储在 preferences（`@ohos.data.preferences`），**非 HUKS 安全区**
- 由于密钥与加密 Token 同存于 preferences，任何可读取 preferences 的进程均可解密 Token，安全强度退化为接近明文存储
- design.md §3.1 指定 `@ohos.security.cryptoFramework`（未要求 HUKS）；NFR-03.3 约束对象是 Token（已加密），未明确约束密钥存储位置
- 此为残余安全观察项，不构成独立 FAIL，但需在报告中记录

**严重级**：观察项（残余风险）

---

## 4. FR-01~FR-06 功能需求验证

### 4.1 API 复用完整性（AC-M07）— 29 个接口

**验证方法**：后端 Controller `@RequestMapping` + 方法级注解 ↔ 移动端 Repository/Retrofit 接口 ↔ spec.md §5.3 接口清单，三方逐条比对。

**后端 29 端点**（`grep @RequestMapping + @(Get|Post|Put|Patch|Delete)Mapping`）：
API-01~29 全部存在，路径与方法与 spec.md §5.3 完全一致。✅

**移动端 API 调用**：

| 模块 | 鸿蒙 Repository | 安卓 Retrofit CkqApi | 端点覆盖 | 方法 | 结论 |
|------|----------------|---------------------|---------|------|------|
| 领域 FR-01 | DomainRepository.ets | CkqApi getDomains/getDomain/getTopicTree/getKnowledgePoint | API-01~04 | GET | ✅ |
| 课程 FR-02 | CourseRepository.ets | CkqApi getMajors/getCourses/getCourseChapters/searchCourse | API-05~08 | GET | ✅ |
| 著作 FR-03 | BookRepository.ets | CkqApi getBooks/getBookDetail/getChapterContent/getReadingProgress/updateReadingProgress | API-09~13 | GET/GET/GET/GET/PUT | ✅ |
| 搜索 FR-04 | SearchRepository.ets | CkqApi search/advancedSearch/getSearchHistory | API-14~16 | GET | ✅ |
| 认证 FR-05 | AuthRepository.ets | CkqApi login/logout/getSession | API-17~19 | POST/POST/GET | ✅ |
| 内容管理 FR-06 | ContentAdminRepository.ets | CkqApi create/update/updateStatus/createBook/createBookChapter/updateBookStatus/getAuditLogs | API-20~26 | POST/PUT/PATCH/POST/POST/PATCH/GET | ✅ |
| 用户管理 FR-05 | UserManagerRepository.ets | CkqApi getUsers/createUser/updateUserStatus | API-27~29 | GET/POST/PATCH | ✅ |

**PATCH 方法验证**（G.RUL.01 修复）：
- 鸿蒙：ContentAdminRepository/UserManagerRepository 调 `HttpClientService.patch` → `HttpMethod.PATCH` → `HttpUtil.request` 中 `'PATCH' as http.RequestMethod` 直传 ✅
- 安卓：CkqApi 使用 `@PATCH` 注解（Retrofit 原生 PATCH）✅

**认证注入验证**：
- 鸿蒙：`HttpClientService.request` 中 `needAuth=true` 时 `TokenManager.buildAuthHeader()` 注入 `Authorization: Bearer <token>`；需登录接口（API-12/13/17/18/20~26/27~29）均传 `needAuth=true` ✅
- 安卓：`HttpUtil.buildOkHttpClient` Token 注入拦截器在 token 非空时添加 `Authorization: Bearer <token>` ✅

**结论**：29 个 API 接口复用完整，方法/路径/认证与 spec 一致。✅（但鸿蒙端导航失效导致这些 API 无法被用户触发，见 §3.1）

### 4.2 DTO 字段名一致性（零转换损耗）

**验证方法**：后端 DTO `@JsonProperty` 中文字段名 ↔ 移动端 model 字段名逐字段比对。

**鸿蒙端模型**（`harmonyos/entry/src/main/ets/models/`）与后端 `@JsonProperty` 比对：
- DomainDTO/MajorDTO/CourseDTO/BookDTO/BookDetailDTO/ChapterContentDTO/KnowledgePointDetailDTO/KnowledgeTopicNode/CourseChapterNode/BookChapterNode/ReadingProgressDTO/SearchResultDTO/SearchHistoryDTO/CourseSearchResultDTO/LoginResponse/SessionDTO/UserDTO/AuditLog/KnowledgePointCreateDTO/BookCreateDTO/BookChapterCreateDTO/ErrorResponse/OfflineCacheModels — **全部字段名与后端 `@JsonProperty` 一致** ✅
- 英文字段（无 @JsonProperty）：`total/list`（PageResult）、`bookId`（ChapterContentDTO）、`courseId/domainId`（CourseSearchResultDTO）、`token/userId/role`（LoginResponse）、`operatorId/operationType`（AuditLog）、`code/message/details`（ErrorResponse）、创建/更新 DTO 全英文字段 — 与后端默认序列化一致 ✅

**安卓端模型**（`android/app/src/main/java/.../model/`）与后端 `@JsonProperty` 比对：同上，**全部字段名一致** ✅

**特例核实 — ReadingProgressUpdateRequest**：
- 后端 `ReadingProgressUpdateRequest.lastChapterId` **无 `@JsonProperty`** → Jackson 序列化字段名为 `lastChapterId`（英文）
- 设计文档 design.md §6.2.9 写为 `最后章节标识: string`（文档误差）
- 移动端两端均用 `lastChapterId`（英文）→ **与后端实际序列化一致** ✅（移动端正确跟随后端实际契约，design.md 文档有误但不影响实现正确性）

**结论**：DTO 字段名零转换损耗。✅

### 4.3 各功能模块验证

#### FR-01 领域知识查询

| 需求 | 鸿蒙端 | 安卓端 | 结论 |
|------|--------|--------|------|
| FR-01.1 领域覆盖（≥8 领域） | DomainRepository GET /api/v1/domains ✅ | 同 ✅ | API ✅ |
| FR-01.2 知识结构树 | DomainTreePage + KnowledgeTopicTree 组件 + API-03 ✅ | 同 ✅ | API/组件 ✅ |
| FR-01.3 知识点内容 | KnowledgePointDetailPage + API-04 ✅ | 同 ✅ | ✅ |
| FR-01.4 面包屑导航 | BreadcrumbNav 组件 ✅ | 同 ✅ | ✅ |
| FR-01.5 关联推荐≥3 | RelatedKnowledgeList 组件 + API-04 关联知识点列表 ✅ | 同 ✅ | ✅ |
| FR-01.6 领域不存在 | ErrorHandler 404 → "资源不存在" + 返回入口 ✅ | 同 ✅ | ✅ |
| MFR-01.1 下拉刷新 | RefreshContainer 组件 ✅ | 同 ✅ | ✅ |
| MFR-01.2 主题树展开/折叠 | KnowledgeTopicTree + expandedTopics 状态 ✅ | 同 ✅ | ✅ |
| MFR-01.3 知识点滑动切换 | SwipeGesture ✅ | 同 ✅ | ✅ |
| MFR-01.4 知识点离线缓存 | OfflineCacheRepository.saveKnowledgePoint/getKnowledgePoint ✅ | Room KnowledgePointCacheDao ✅ | ✅ |
| MFR-01.5 查询路径≤4步 | 首页→领域→主题→知识点=3步 ✅ | 同 ✅ | ✅ |
| **页面导航** | ❌ **导航失效（B-01）** | ✅ NavGraph 正常 | **HM ❌ / AND ✅** |

#### FR-02 课程浏览

| 需求 | 鸿蒙端 | 安卓端 | 结论 |
|------|--------|--------|------|
| FR-02.1 专业列表≥5 | MajorList + API-05 ✅ | 同 ✅ | ✅ |
| FR-02.2 专业课程≥6 | CourseListPage + API-06 ✅ | 同 ✅ | ✅ |
| FR-02.3 课程章节 | CourseChapterPage + API-07 ✅ | 同 ✅ | ✅ |
| FR-02.4 课程内检索 | CourseSearchPage + API-08 ✅ | 同 ✅ | ✅ |
| FR-02.5 领域映射标识 | DomainMappingBadge ✅ | 同 ✅ | ✅ |
| FR-02.6 专业不存在 | ErrorHandler 404 ✅ | 同 ✅ | ✅ |
| MFR-02.1 课程横向卡片 | CourseCardSwiper ✅ | 同 ✅ | ✅ |
| MFR-02.2 章节树手势导航 | CourseChapterTree ✅ | 同 ✅ | ✅ |
| MFR-02.3 课程离线缓存 | OfflineCacheRepository.saveCourseChapter ✅ | Room CourseChapterCacheDao ✅ | ✅ |
| MFR-02.4 下拉刷新课程 | RefreshContainer ✅ | 同 ✅ | ✅ |
| **页面导航** | ❌ **导航失效（B-01）** | ✅ | **HM ❌ / AND ✅** |

#### FR-03 著作阅读

| 需求 | 鸿蒙端 | 安卓端 | 结论 |
|------|--------|--------|------|
| FR-03.1 著作列表≥10 | BookList + API-09 ✅ | 同 ✅ | ✅ |
| FR-03.2 著作信息 | BookInfoView + API-10 ✅ | 同 ✅ | ✅ |
| FR-03.3 在线阅读 | ChapterReader + API-11 ✅ | 同 ✅ | ✅ |
| FR-03.4 目录导航 | BookCatalogTree 可折叠 ✅ | 同 ✅ | ✅ |
| FR-03.5 阅读进度恢复 | API-12 GET + API-13 PUT + ReadingPreference ✅ | 同 ✅ | ✅ |
| FR-03.6 字号调节 | FontSizeControl 三档 ✅ | 同 ✅ | ✅ |
| FR-03.7/8 著作/章节不存在 | ErrorHandler 404 ✅ | 同 ✅ | ✅ |
| MFR-03.1 左右滑动翻页 | SwipePageDetector ✅ | 同 ✅ | ✅ |
| MFR-03.2 进度同步 | API-13 PUT ✅ | 同 ✅ | ✅ |
| MFR-03.3 字号捏合手势 | PinchGesture ✅ | 同 ✅ | ✅ |
| MFR-03.4 横竖屏切换 | ResponsiveUtil/orientation ✅ | 同 ✅ | ✅ |
| MFR-03.5 阅读偏好持久化 | OfflineCacheRepository.saveReadingPreference ✅ | Room ReadingPreferenceDao ✅ | ✅ |
| MFR-03.6 著作离线缓存 | OfflineCacheRepository.saveChapter ✅ | Room ChapterCacheDao ✅ | ✅ |
| **页面导航** | ❌ **导航失效（B-01）** | ✅ | **HM ❌ / AND ✅** |

#### FR-04 全文检索

| 需求 | 鸿蒙端 | 安卓端 | 结论 |
|------|--------|--------|------|
| FR-04.1 全文搜索 | SearchRepository API-14 ✅ | 同 ✅ | ✅ |
| FR-04.2 结果排序 | 后端 ES BM25 排序（复用） ✅ | 同 ✅ | ✅ |
| FR-04.3 分类筛选 | TypeFilter 组件 + type 参数 ✅ | 同 ✅ | ✅ |
| FR-04.4 高级检索 | AdvancedSearchPage + API-15 ✅ | 同 ✅ | ✅ |
| FR-04.5 关键词高亮 | HighlightText 组件 + API-11 q 参数 ✅ | 同 ✅ | ✅ |
| FR-04.6 无结果处理 | NoResultGuide 组件 ✅ | 同 ✅ | ✅ |
| FR-04.7 响应≤2s | 后端保障 + 超时 30s（静态无法验证运行时） | 同 | ⚠️ 静态部分 |
| FR-04.8 搜索历史 | SearchHistoryList + API-16 ✅ | 同 ✅ | ✅ |
| MFR-04.1 语音输入 | SpeechRecognizerUtil ✅ | 同 ✅ | ✅ |
| MFR-04.2 历史快捷清除 | SearchHistoryList 左滑删除/清空 ✅ | 同 ✅ | ✅ |
| MFR-04.3 结果卡片点击 | SearchResultCard 跳转 ✅ | 同 ✅ | ✅ |
| MFR-04.4 懒加载 | SearchResultList onReachEnd ✅ | 同 ✅ | ✅ |
| **页面导航** | ❌ **导航失效（B-01）** | ✅ | **HM ❌ / AND ✅** |

#### FR-05 RBAC 权限

| 需求 | 鸿蒙端 | 安卓端 | 结论 |
|------|--------|--------|------|
| FR-05.1 用户登录 | AuthRepository API-17 ✅ | 同 ✅ | ✅ |
| FR-05.2 角色权限控制 | AuthViewModel.hasRole + 后端 RBAC ✅ | 同 ✅ | ✅ |
| FR-05.3 未登录访问 | 公开目录可浏览，正文需登录 ✅ | 同 ✅ | ✅ |
| FR-05.4 凭证错误不泄露 | ErrorHandler 通用消息 ✅ | 同 ✅ | ✅ |
| MFR-05.1 生物识别登录 | BiometricAuthUtil + LoginPage.startBiometricLogin ✅ | 同 ✅ | ✅ |
| MFR-05.2 Token Keystore | TokenSecureStore（cryptoFramework）✅ 残余 O-01 | Android Keystore ✅ | HM ⚠️ / AND ✅ |
| MFR-05.3 会话超时自动登出 | HttpClientService 401→clearSession+RouterUtil.replace | ⚠️ **结构修复但失效（B-01）** | HttpUtil 401→authInterceptor.onUnauthorized | ❌ **修复不完整（H-01）** | **HM ❌ / AND ❌** |
| MFR-05.4 锁定提示 | AuthViewModel lockMessage ✅ | 同 ✅ | ✅ |
| MFR-05.5 未登录引导返回 | LoginPage redirect + popToName ✅ | 同 ✅ | ✅ |

#### FR-06 内容管理

| 需求 | 鸿蒙端 | 安卓端 | 结论 |
|------|--------|--------|------|
| FR-06.1 知识点录入 | ContentAdminRepository API-20 ✅ | 同 ✅ | ✅ |
| FR-06.2 知识点编辑 | API-21 PUT ✅ | 同 ✅ | ✅ |
| FR-06.3 内容上下架 | StatusToggle + API-22/25 PATCH ✅ | 同 ✅ | ✅ |
| FR-06.4 字段完整性校验 | ValidationHint + 后端 400 ✅ | 同 ✅ | ✅ |
| MFR-06.1 富文本编辑器 | RichTextEditor 组件 ✅ | 同 ✅ | ✅ |
| MFR-06.2 图片上传 | ImagePickerUtil ✅ | 同 ✅ | ✅ |
| MFR-06.3 触屏适配≥44dp | 控件尺寸 ≥44 ✅ | 同 ✅ | ✅ |
| MFR-06.4 截图保护 | ScreenshotGuard + ScreenshotGuardUtil（context）✅ | ScreenshotGuard + FLAG_SECURE ✅ | ✅ |
| MFR-06.5 上下架操作 | API-22/25 PATCH ✅ | 同 ✅ | ✅ |
| **页面导航** | ❌ **导航失效（B-01）** | ✅ | **HM ❌ / AND ✅** |

### 4.4 FR 验证结论

| 端 | FR-01 | FR-02 | FR-03 | FR-04 | FR-05 | FR-06 |
|----|-------|-------|-------|-------|-------|-------|
| 鸿蒙 | ❌（导航） | ❌（导航） | ❌（导航） | ❌（导航） | ❌（导航+401） | ❌（导航） |
| 安卓 | ✅ | ✅ | ✅ | ✅ | ⚠️（401 导航缺失） | ✅ |

> 鸿蒙端 FR-01~FR-06 全部失败，根因是导航系统完全失效（B-01），非业务逻辑缺陷。安卓端 FR-01~FR-04/06 通过，FR-05 因 MFR-05.3 401 导航缺失（H-01）部分失败。

---

## 5. NFR-01~NFR-06 非功能需求验证

### 5.1 NFR-01 性能

| 需求 | 验证 | 结论 |
|------|------|------|
| NFR-01.1 搜索≤2s | 后端 ES BM25 + 移动端超时 30s；运行时无法静态验证 | ⚠️ 静态部分 |
| NFR-01.2 冷启动≤3s | EntryAbility 延迟初始化 + MetricsUtil coldStart 计时；运行时无法验证 | ⚠️ 静态部分 |
| NFR-01.3 页面切换≤1s | NavPathStack/Navigation Compose；鸿蒙导航失效（B-01） | HM ❌ / AND ⚠️ |
| NFR-01.4 60fps 滚动 | LazyForEach/LazyColumn 虚拟化 | ✅ 静态 |
| NFR-01.5 API 响应≤2s | connectTimeout 10s/readTimeout 30s | ✅ 静态 |
| NFR-01.6 ≥10 万条目 | 后端 ES 分片（复用），移动端分页 | ✅ 静态 |

### 5.2 NFR-02 可用性

| 需求 | 验证 | 结论 |
|------|------|------|
| NFR-02.1 可用性≥99.5% | 后端保障（复用） | ✅ |
| NFR-02.2 失败重试≤3次 | RetryHandler 仅 GET 指数退避 3 次 | ✅ |
| NFR-02.3 离线缓存 | OfflineCacheRepository（KP/章节/课程章节）+ Room DAO；离线优先策略 | ✅ |
| NFR-02.4 弱网优化 | 请求合并/大文本懒加载/骨架屏 | ✅ 静态 |
| NFR-02.5 故障恢复≤30min | 后端保障 | ✅ |
| NFR-02.6 数据持久≥99.99% | 后端保障 | ✅ |
| 领域列表离线缓存（G.RUL.07 Low 观察项） | 未实现（TODO 注释残留） | 📋 观察项 |

### 5.3 NFR-03 安全

| 需求 | 鸿蒙端 | 安卓端 | 结论 |
|------|--------|--------|------|
| NFR-03.1 HTTPS | HttpUtil 强制 https:// ✅ | HttpUtil http scheme 拒绝 ✅ | ✅ |
| NFR-03.2 SSL 证书校验 | 系统默认校验，无证书锁定（S.NET.02 观察项） | 系统默认 + CertificatePinner **占位 pin（M-01 回归）** | HM 📋 / AND ❌ |
| NFR-03.3 Token Keystore | cryptoFramework 加密，密钥明文存 preferences（O-01 残余） | Android Keystore ✅ | HM ⚠️ / AND ✅ |
| NFR-03.4 生物识别 | userIAM.userAuth + 随机 challenge ✅ | BiometricPrompt ✅ | ✅ |
| NFR-03.5 密码存储 | 后端 bcrypt（复用），移动端不存密码 | 同 | ✅ |
| NFR-03.6 权限隔离 | 403 无权限提示 + 后端 RBAC | 同 | ✅ |
| NFR-03.7 操作审计 | AuditLogList + API-26 | 同 | ✅ |
| NFR-03.8 登录防暴力 | 后端 Redis 计数 + MFR-05.4 锁定提示 | 同 | ✅ |
| NFR-03.9 截图保护 | ScreenshotGuard + setWindowPrivacyMode ✅ | ScreenshotGuard + FLAG_SECURE ✅ | ✅ |

### 5.4 NFR-04 兼容性

| 需求 | 验证 | 结论 |
|------|------|------|
| NFR-04.1 鸿蒙 HarmonyOS NEXT 5.0+ | ArkTS 5.0 + ArkUI + @kit.* API | ✅ |
| NFR-04.2 安卓 Android 10+ (API 29+) | minSdk 29, targetSdk 34, Kotlin 1.9+ | ✅ |
| NFR-04.3 屏幕适配 | ResponsiveUtil / WindowSizeClass + 断点 | ✅ 静态 |
| NFR-04.4 API 向后兼容 | /api/v1 前缀固定 | ✅ |
| NFR-04.5 深色模式 | ThemeUtil + ColorMode / Material3 深色主题 + values-night | ✅ |

### 5.5 NFR-05 可维护性

| 需求 | 验证 | 结论 |
|------|------|------|
| NFR-05.1 组件化架构 | 公共组件（BreadcrumbNav/KnowledgeTopicTree/HighlightText/EmptyState/RefreshContainer 等）跨页面复用 | ✅ |
| NFR-05.2 API 契约版本化 | /api/v1 前缀 | ✅ |
| NFR-05.3 结构化日志 | Logger + hilog/StructuredLogger | ✅ |
| NFR-05.4 监控指标 | MetricsUtil + hiAppEvent/Firebase Performance | ✅ 静态 |
| NFR-05.5 内容可配置 | 后端内容管理，移动端在线请求最新 | ✅ |
| 装饰器一致性（G.RUL.03 观察项） | pages V1 @Component vs components V2 @ComponentV2 | 📋 观察项 |

### 5.6 NFR-06 易用性

| 需求 | 验证 | 结论 |
|------|------|------|
| NFR-06.1 查询路径≤4步 | 3 步 | ✅ |
| NFR-06.2 深色模式 | ThemeUtil + Material3 | ✅ |
| NFR-06.3 无障碍 | accessibilityLabel/semantic（静态部分） | ⚠️ 静态部分 |
| NFR-06.4 学习成本 | 空状态引导 + 操作提示 | ✅ |
| NFR-06.5 空状态引导 | EmptyState 组件 | ✅ |

---

## 6. design.md 设计约束验证

| 约束 | 验证 | 结论 |
|------|------|------|
| CO-M01 原生（禁 WebView） | ArkTS/Compose 原生，无 WebView | ✅ |
| CO-M02 平台隔离双端独立 | harmonyos/ + android/ 独立代码库 | ✅ |
| CO-M03 后端零改动 | backend/ 未修改（29 接口与 spec 一致） | ✅ |
| CO-M04 完整复刻 Web 6 模块 | API 层 6 模块全覆盖；但鸿蒙导航失效导致功能不可用 | HM ❌ / AND ✅ |
| CO-M05 ≥10 万条目 | 后端 ES（复用） | ✅ |
| CO-M06 8 领域 | 后端 DomainController（复用） | ✅ |
| CO-M07 5 专业 | 后端 MajorController（复用） | ✅ |
| CO-M08 EARS 格式 | spec.md 文档格式 | ✅ |
| CO-M09 简体中文 | 界面/文档中文 | ✅ |
| CO-M10 Keystore 禁明文 | 鸿蒙密钥明文存 preferences（O-01 残余）；安卓 Keystore ✅ | HM ⚠️ / AND ✅ |
| CO-M11 范围（无 iOS/视频/考试/社交/付费） | scope 符合 | ✅ |
| CO-M12 开发环境 | DevEco Studio / Android Studio 配置 | ✅ |
| CO-M13 上架原生体验 | 原生 | ✅ |
| §4.1.1 @ComponentV2 + @Local/@Param | pages 用 @Component V1（G.RUL.03 观察项） | 📋 观察项 |
| §7.4.2 禁止 any/Any | 鸿蒙无 any；安卓 JsonParser 已修复泛型 ✅ | ✅ |
| §10 项目结构 | 双端目录结构与 design.md §10.1/10.2 一致 | ✅ |

---

## 7. 测试覆盖核查

| 端 | 测试文件数 | 覆盖导航/401 | 结论 |
|----|-----------|-------------|------|
| 鸿蒙 | 23 | 无测试引用 RouterUtil/setStack/NavPathStack/Navigation | ❌ 导航缺陷未被测试覆盖 |
| 安卓 | 23 | 无测试引用 onUnauthorized/navigateLogin/401/AuthInterceptor | ❌ 401 导航缺陷未被测试覆盖 |

> 测试套件未覆盖导航与 401 流程，导致 B-01 和 H-01 未被测试发现。本环境无法执行测试（无 Java/Maven/Node.js），测试编译/运行正确性无法静态验证，但测试覆盖缺口已确认。

---

## 8. 最终判定

### 8.1 失败项汇总

| # | 编号 | 严重级 | 端 | 缺陷 | FAIL 触发 |
|---|------|--------|----|------|-----------|
| 1 | B-01 | Blocker | 鸿蒙 | 页面导航系统完全失效（RouterUtil.setStack 从未调用，无 Navigation 组件，无 NavPathStack） | ✅ 触发 |
| 2 | H-01 | High | 安卓 | G.RUL.02 修复不完整：401 仅清 Token，未跳转登录页、未更新 isLoggedIn 状态 | ✅ 触发 |
| 3 | M-01 | Medium | 安卓 | S.NET.01 修复引入回归：CertificatePinner 占位 pin 拒绝所有真实 HTTPS 连接 | ✅ 触发 |

### 8.2 判定

**VERDICT: FAIL**

**判定依据**：
1. **Blocker 级缺陷 B-01**：鸿蒙端页面导航系统完全失效，导致 FR-01~FR-06 全部多页面流程在鸿蒙端不可用，MFR-05.3 会话超时跳转登录页在鸿蒙端失效。这是架构级缺陷，任何单功能修复均无法弥补。
2. **High 级缺陷 H-01**：安卓端 G.RUL.02（401 会话超时自动登出）修复不完整，MFR-05.3 的"跳转登录页"与"清除会话状态"要求未满足。
3. **Medium 级缺陷 M-01**：安卓端 S.NET.01（证书锁定）修复引入回归，占位 pin 会导致所有 HTTPS 请求失败。

### 8.3 修复后复验建议

修复代理需按以下优先级修复后重新提交验证：
1. **B-01（最高优先级）**：在鸿蒙端初始化导航基础设施——在 EntryAbility 或根组件创建 `NavPathStack` 并通过 `RouterUtil.setStack()` 注入；或改用 `Navigation` 组件 + `NavDestination` 声明式路由；或改用 `@ohos.router.pushUrl` 命令式路由。修复后验证 HomePage 6 模块入口可跳转、401 可跳转登录页。
2. **H-01**：在安卓端 401 响应链路中补充——调用 `AuthViewModel.onUnauthorized()` 更新 isLoggedIn 状态，并在 `isLoggedIn` 变为 false 时调用 `RouterUtil.navigateLogin()` 跳转登录页（或在 NavGraph 添加全局 auth 守卫）。
3. **M-01**：将安卓端 CertificatePinner 占位 pin 替换为后端真实证书 sha256 指纹，或移除 CertificatePinner 直至获取真实 pin（避免占位值破坏功能）。

---

## 9. 报告位置

- 本报告：`.resultverify/verification_report_mobile.md`
- 历史报告（Web 端）：`.resultverify/verification_report.md` / `_r2.md` / `_r3.md`
- 代码审查报告：`report/BuiltinRulesReviewer.json` / `report/SecurityReviewer.json`

---

*报告结束*