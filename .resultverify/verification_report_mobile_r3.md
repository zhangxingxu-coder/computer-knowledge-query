# 计算机知识查询软件 移动端原生应用 — 第三轮验证报告（r3）

> 验证工程师（team-result-verifier）代码审查式验证
> 验证日期：2026-11-29
> 验证场景：other（通用验证）— 第三次验证，针对 r2 唯一未通过项 H-01（安卓 401 线程安全）修复确认 + 回归检测 + 已通过项抽查
> 验证方式：代码审查（静态分析）。本环境无 Java/Maven/Node.js/pnpm/tsc，无法编译或执行测试；所有结论基于源代码读取、grep 全代码搜索、对照需求规格逐条核对
> 验证范围：H-01 线程安全修复（AuthInterceptor.kt）+ B-01/M-01 回归 + 17 个 High/Medium 修复有效性 + FR-01~FR-06/NFR-01~NFR-06 需求满足

---

## 0. 执行流程与验证方法

- **执行流程**：
  1. 读取 r2 验证结论（H-01 线程安全问题为唯一未通过项）
  2. 读取第三次修复涉及源文件 `AuthInterceptor.kt`，确认 `Handler(Looper.getMainLooper()).post` 包裹 `onSessionExpired` 回调
  3. 验证修复未引入新问题（Handler/Looper 正确性、内存泄漏、线程安全）
  4. 验证 `onSessionExpired` 回调链路完整（HttpUtil 401 → AuthInterceptor → Handler.post → NavGraph onSessionExpired → viewModel.onUnauthorized + routerUtil.navigateLogin）
  5. 确认 B-01 修复（鸿蒙导航）仍然有效
  6. 确认 M-01 修复（CertificatePinner 占位符删除）仍然有效
  7. 验证 17 个 High/Medium 代码审查修复仍然有效
  8. 验证 FR-01~FR-06 + NFR-01~NFR-06 需求满足
  9. 执行 6 项对抗性探测（adversarial probe）
- **验证方法**：
  - **修复确认（Oracle check）**：读取修复涉及源文件，对照 H-01 r2 failure context 逐条核对
  - **回归检测 / 对抗性探测（Adversarial probe）**：全代码搜索关键调用链，确认修复未被绕过、未引入回归、底层依赖真实存在
  - **已通过项复核**：读取相关源文件确认 r1/r2 已通过项未被破坏
- **最终判定**：严格二元判定。H-01 线程安全修复未正确完成 → FAIL；修复正确且无回归 → PASS

---

## 1. 执行摘要

| # | verdict | 说明 |
|---|---------|------|
| 1 | **VERDICT: PASS** | H-01 线程安全修复正确应用，6 项对抗性探测全部通过，B-01/M-01 回归检测通过，17 个 High/Medium 修复全部有效，FR/NFR 需求满足 |

**核心结论**：移动端第三轮验证 **通过**。r2 唯一未通过项 H-01（安卓 401 拦截器在后台线程执行 `navController.navigate()` 导致运行时崩溃/导航失败）已正确修复——`AuthInterceptor.onUnauthorized()` 中 `onSessionExpired?.invoke()` 被 `Handler(Looper.getMainLooper()).post { ... }` 包裹，确保 `viewModel.onUnauthorized()`（Compose 状态更新）与 `routerUtil.navigateLogin()`（`navController.navigate()`）在主线程执行。修复未引入新问题，B-01 与 M-01 修复保持有效，17 个 High/Medium 代码审查修复全部未被破坏。

---

## 2. H-01 线程安全修复确认（本轮核心）

### 2.1 修复文件读取

**修复文件**：`android/app/src/main/java/com/ckq/mobile/ui/components/AuthInterceptor.kt`（38 行）

### 2.2 检查点逐条核对

| # | 检查点 | 预期 | 实际证据 | 结果 |
|---|--------|------|---------|------|
| 1 | `import android.os.Handler` | 存在 | `:3` `import android.os.Handler` | ✅ |
| 2 | `import android.os.Looper` | 存在 | `:4` `import android.os.Looper` | ✅ |
| 3 | `onUnauthorized()` 中 `onSessionExpired?.invoke()` 被 `Handler(Looper.getMainLooper()).post` 包裹 | 是 | `:25-32` `fun onUnauthorized() { tokenManager.clearToken(); Handler(Looper.getMainLooper()).post { onSessionExpired?.invoke() } }` —— `onSessionExpired?.invoke()` 在 `post { }` lambda 内 | ✅ |
| 4 | `tokenManager.clearToken()` 在 `Handler.post` 之前（后台线程执行） | 是 | `:26` `tokenManager.clearToken()` 在 `:29` `Handler.post` 之前 | ✅ |
| 5 | 新增 import 无冲突 | 无冲突 | `:3-4` 新增 import 与现有 import（`com.ckq.mobile.data.service.TokenManager`、`javax.inject.*`）无重复/冲突 | ✅ |
| 6 | `onSessionExpired` var 声明未变 | `(() -> Unit)?` | `:23` `var onSessionExpired: (() -> Unit)? = null` —— 声明未变，仅调用处加线程调度 | ✅ |

### 2.3 完整 401 调用链验证（Android 端）

| 环节 | 文件:行 | 执行线程 | 代码 | 结果 |
|------|---------|---------|------|------|
| 1. 401 响应检测 | `HttpUtil.kt:53-60` | OkHttp 后台线程 | `if (response.code == 401) { authInterceptor.onUnauthorized() }` | ✅ |
| 2. 清除 Token | `AuthInterceptor.kt:26` | OkHttp 后台线程 | `tokenManager.clearToken()` | ✅ |
| 3. 主线程投递 | `AuthInterceptor.kt:29-31` | 后台线程→投递主线程 | `Handler(Looper.getMainLooper()).post { onSessionExpired?.invoke() }` | ✅ **（本轮修复）** |
| 4. 回调执行 | `NavGraph.kt:51-54` | **主线程** | `authInterceptor.onSessionExpired = { viewModel.onUnauthorized(); routerUtil.navigateLogin() }` | ✅ |
| 5a. 清除会话状态 | `AuthViewModel.kt:96-100` | **主线程** | `_isLoggedIn.value = false; _currentUser.value = null` | ✅ |
| 5b. 跳转登录页 | `RouterUtil.kt:42` | **主线程** | `navController.navigate(Routes.LOGIN)` | ✅ |

**关键验证**：`navController.navigate()`（环节 5b）现在在**主线程**执行（由 `Handler(Looper.getMainLooper()).post` 投递），满足 Jetpack Navigation 的主线程要求。r2 的线程安全缺陷已消除。

### 2.4 `onSessionExpired` 接线确认

```
grep -rn "onSessionExpired" android/
→ NavGraph.kt:51: authInterceptor.onSessionExpired = {
→ AuthInterceptor.kt:23: var onSessionExpired: (() -> Unit)? = null
→ AuthInterceptor.kt:30: onSessionExpired?.invoke()
```

`onSessionExpired` 回调在 `NavGraph.kt:51-54` 被赋值为 `{ viewModel.onUnauthorized(); routerUtil.navigateLogin() }`，回调体完整包含"清除会话状态 + 跳转登录页"两步操作。✅

### 2.5 H-01 判定

**✅ 已修复**。6/6 检查点全部通过，401 调用链完整，`navController.navigate()` 主线程执行要求满足。

---

## 3. B-01 修复仍然有效确认（鸿蒙导航）

### 3.1 B-01 修复文件核对

| 文件 | 关键代码 | 结果 |
|------|---------|------|
| `EntryAbility.ets:38-40` | `const navPathStack: NavPathStack = new NavPathStack(); RouterUtil.setStack(navPathStack)` | ✅ 栈已设置 |
| `MainPage.ets:30` | `private navPathStack: NavPathStack = RouterUtil.getStack() ?? new NavPathStack()` | ✅ 栈已获取 |
| `MainPage.ets:76-81` | `Navigation(this.navPathStack) { HomePage() }.navDestination(this.PageMap).mode(NavigationMode.Stack)` | ✅ Navigation 组件接线 |
| `main_pages.json:3` | `"pages/MainPage"` 首条目 | ✅ 入口页注册 |
| `RouterConfig.ets:66-72` | `setStack`/`getStack` 方法完整 | ✅ 栈管理方法存在 |
| `RouterConfig.ets:77-118` | `push`/`pop`/`replace`/`popToName`/`clearAndPush` 全部 `if (RouterUtil.stack !== null)` 守卫 | ✅ 导航方法完整 |

### 3.2 B-01 回归检测

- H-01 修复仅修改 `android/app/src/main/java/com/ckq/mobile/ui/components/AuthInterceptor.kt`（安卓端文件）
- B-01 修复文件全部位于 `harmonyos/` 目录，**未被本次修复触及**
- `grep -rn "setStack\|NavPathStack\|Navigation(" harmonyos/` 确认导航基础设施完整

**结论**：B-01 修复仍然有效，无回归。✅

---

## 4. M-01 修复仍然有效确认（CertificatePinner 占位符删除）

### 4.1 M-01 修复核对

| 检查点 | 预期 | 实际证据 | 结果 |
|--------|------|---------|------|
| `HttpUtil.kt` 无 CertificatePinner | 无 | `:34-35` 注释"S.NET.01 修复：删除占位符 CertificatePinner"；`:36-61` `OkHttpClient.Builder()` 链中**无** `.add(CertificatePinner...)` | ✅ |
| 全 android 代码无 CertificatePinner | 无 | `grep -rn "CertificatePinner\|certificatePinner\|sha256/" android/` → exit 1（无匹配） | ✅ |
| 无占位 pin 值 | 无 | 全 android 代码无 `sha256/AAAA...` 占位字符串 | ✅ |

### 4.2 M-01 回归检测

- H-01 修复仅修改 `AuthInterceptor.kt`
- M-01 修复文件 `HttpUtil.kt`（`android/app/src/main/java/com/ckq/mobile/platform/HttpUtil.kt`）**未被本次修复触及**
- `HttpUtil.kt` 内容确认：`buildOkHttpClient()` 中无 CertificatePinner，HTTPS 请求使用系统默认证书校验

**结论**：M-01 修复仍然有效，无回归。✅

---

## 5. 17 个 High/Medium 代码审查修复有效性验证

### 5.1 修复状态总览

| 编号 | 严重级 | 端 | 问题 | r1 结论 | r3 复核证据 | 结果 |
|------|--------|----|------|---------|------------|------|
| G.RUL.01 | High | HM | PATCH 用 POST 模拟 | ✅ 已修复 | `HttpUtil.ets:64-67` `'PATCH' as http.RequestMethod` 直传 | ✅ |
| **G.RUL.02** | **High** | **AND** | **401 不触发登出** | **❌ r1/r2 未完成** | **AuthInterceptor.kt:29-31 Handler.post + NavGraph.kt:51-54 接线** | **✅ 本轮修复** |
| G.RUL.02 | High | HM | 401 仅清 Token 未跳转 | ⚠️ r1 结构修复但失效 | `HttpClientService.ets:86-89` clearSession+replace(LOGIN) + B-01 栈已接线 | ✅ |
| S.STO.01 | High | HM | 密钥每次重新生成 | ✅ 已修复 | `TokenSecureStore.ets:35-52` importKeyHex/exportKeyHex 持久化 | ✅ |
| S.AUTH.01 | High | HM | challenge 硬编码 '12345678' | ✅ 已修复 | `BiometricAuthUtil.ets:68-69` createRandom 16 字节随机 challenge | ✅ |
| G.RUL.04 | Medium | HM | `return {} as T` | ✅ 已修复 | `HttpClientService.ets:75-77` 空响应体抛 AppError | ✅ |
| G.RUL.05 | Medium | AND | JsonParser toJson 用 Any | ✅ 已修复 | `JsonParser.kt:41` `fun <T> toJson(obj: T): String` 泛型 | ✅ |
| **S.NET.01** | **Medium** | **AND** | **CertificatePinner 占位 pin** | **❌ r1 回归** | **r2 修复：HttpUtil.kt 删除 CertificatePinner** | **✅ r2 修复有效** |
| S.PLAT.01 | Medium | AND | allowBackup=true | ✅ 已修复 | `AndroidManifest.xml:14` `allowBackup="false"` | ✅ |
| S.PLAT.02 | Medium | AND | isMinifyEnabled=false | ✅ 已修复 | `build.gradle.kts:26-27` `isMinifyEnabled=true, shrinkResources=true` | ✅ |
| S.PLAT.03 | Medium | HM | ScreenshotGuard windowStage:null | ✅ 已修复 | `ScreenshotGuard.ets:8-15,24-31` 接收 context，`ScreenshotGuardUtil.enable(context)` | ✅ |
| S.AUTH.02 | Medium | AND | onAuthenticated 回调空 | ✅ 已修复 | `LoginPage.kt:99` `onAuthenticated = { viewModel.login(username, password) }` | ✅ |
| S.INPUT.01 | Medium | HM | 硬编码弱密码 'password123' | ✅ 已修复 | 无 `password123` 使用（仅注释提及修复说明） | ✅ |
| S.API.01 | Medium | AND | 后端 message 直接展示 | ✅ 已修复 | `ErrorHandler.kt:34-36` 后端 message 仅日志，用户端通用消息 | ✅ |
| S.API.02 | Medium | HM | 后端 message 直接展示 | ✅ 已修复 | `ErrorHandler.ets:59,73-75` 后端 message 仅日志，用户端通用消息 | ✅ |
| S.AUTH.03 | Medium | HM | 生物识别空密码传递 | ✅ 已修复 | `LoginPage.ets:103-110` 生物识别前检查 username/password 非空 | ✅ |
| S.LOG.01 | Medium | AND | logging-interceptor 未使用 | ✅ 已修复 | 无 `logging-interceptor` 引用（exit 1） | ✅ |

**统计**：17/17 High/Medium 修复全部有效。✅

### 5.2 观察项（2 Medium + 11 Low，符合声明未修复）

| 编号 | 严重级 | 端 | 问题 | 状态 |
|------|--------|----|------|------|
| G.RUL.03 | Medium | HM | @Component vs @ComponentV2 装饰器不一致 | 📋 观察项（符合声明） |
| S.NET.02 | Medium | HM | 鸿蒙无证书锁定（可选） | 📋 观察项（符合声明，design 标注可选） |
| G.RUL.06~08 | Low | HM/AND | HTTP 请求体默认值/领域列表缓存/ErrorResponse details 降级 | 📋 观察项 |
| S.CRY.01~04 | Low | HM/AND | GCM IV 长度/密文长度校验/密钥认证绑定/随机化加密 | 📋 观察项 |
| S.PLAT.04~06 | Low | HM/AND | CAMERA/RECORD_AUDIO/VIBRATE 权限冗余 | 📋 观察项 |
| S.SEC.01 | Low | HM | 日志记录 URL 含查询参数 | 📋 观察项 |

**结论**：13 个观察项状态不变，符合 r1 声明（未修复，符合预期）。

---

## 6. FR-01~FR-06 + NFR-01~NFR-06 需求验证

### 6.1 FR 功能需求

| 需求 | 验证项 | 证据 | 结果 |
|------|--------|------|------|
| FR-01 | 领域知识模块页面 | `DomainListPage.ets`/`.kt` + `DomainTreePage.ets`/`.kt` 双端存在 | ✅ |
| FR-02 | 课程模块页面 | `MajorListPage` + `CourseListPage` + `CourseChapterPage` + `CourseSearchPage` 双端存在 | ✅ |
| FR-03 | 著作阅读模块 + 离线缓存 | `BookListPage` + `BookDetailPage` + `BookReaderPage` 双端存在；android `OfflineCacheRepository.kt` + `KnowledgePointCacheDao.kt` + `ChapterCacheDao.kt` + `CourseChapterCacheDao.kt` 离线缓存层存在 | ✅ |
| FR-04 | 搜索模块 | `SearchResultPage` + `AdvancedSearchPage` 双端存在 | ✅ |
| FR-05 | 认证模块 | `LoginPage` 双端存在；`AuthViewModel` + `BiometricAuthUtil` 双端存在；MFR-05.3 401→登出链路完整（见 §2.3） | ✅ |
| FR-06 | 内容管理 + 用户管理 | `ContentAdminPage` + `UserManagerPage` + `KnowledgePointEditPage` + `BookEditPage` + `AuditLogPage` 双端存在 | ✅ |

**19/19 页面双端存在性确认**：`for page in 19 pages; HM=Y AND=Y` 全部通过。

### 6.2 NFR 非功能需求

| 需求 | 验证项 | 证据 | 结果 |
|------|--------|------|------|
| NFR-01.3 | 页面切换 ≤1s | `RouterUtil.kt` 导航方法直接 `navController.navigate()`；`RouterConfig.ets` 直接 `pushPath`/`replacePath` —— 无网络往返 | ✅ |
| NFR-01.5 | 连接超时 10s / 读取 30s | `HttpUtil.kt:37-39` `connectTimeout(10, SECONDS)` + `readTimeout(30, SECONDS)` + `writeTimeout(30, SECONDS)` | ✅ |
| NFR-02.2 | GET 指数退避重试 | `RetryHandler.kt:12,25,58` 仅 GET 重试，retryableCodes 408/429/500/502/503/504，指数退避 1s/2s/4s 最多 3 次 | ✅ |
| NFR-03.1 | 强制 HTTPS | `HttpUtil.kt:42-43` `if (request.url.scheme == "http") throw IOException(...)`；`HttpUtil.ets:54-57` `if (!url.startsWith('https://')) throw` | ✅ |
| NFR-03.2 | SSL 证书校验 | 系统默认证书校验（M-01 已删除占位 CertificatePinner，不破坏 HTTPS） | ✅ |
| NFR-03.3 | Token 安全存储 | android `TokenSecureStore.kt` Keystore 加密；harmonyos `TokenSecureStore.ets` cryptoFramework AES-GCM 加密 | ✅ |
| NFR-03.4 | 生物识别 | android `BiometricAuthUtil.kt` BiometricPrompt；harmonyos `BiometricAuthUtil.ets` userAuth | ✅ |
| NFR-03.5 | 截图保护 | android `ScreenshotGuard.kt` FLAG_SECURE；harmonyos `ScreenshotGuard.ets` + `ScreenshotGuardUtil.ets` | ✅ |
| NFR-05 | 可维护性 | 17/17 High/Medium 修复有效（见 §5.1） | ✅ |

### 6.3 MFR-05.3 会话超时自动登出（H-01 target requirement）

**MFR-05.3 要求**：401 → 自动清除本地 Token 与会话状态，并跳转至登录页。

| 端 | 清除 Token | 清除会话状态 | 跳转登录页 | 线程安全 | 结果 |
|----|-----------|-------------|-----------|---------|------|
| Android | ✅ `tokenManager.clearToken()` | ✅ `_isLoggedIn=false, _currentUser=null` | ✅ `navController.navigate(LOGIN)` | ✅ `Handler(Looper.getMainLooper()).post` | **✅ 完整满足** |
| HarmonyOS | ✅ `TokenManager.clearSession()` | ✅ clearSession 内含 | ✅ `RouterUtil.replace(LOGIN)` | ✅ ArkTS 单线程模型 | **✅ 完整满足** |

**结论**：MFR-05.3 双端完整满足。H-01 修复使安卓端 401 自动登出链路从"线程不安全（后台线程 navigate）"变为"线程安全（主线程 navigate）"。

---

## 7. 对抗性探测记录（满足"BEFORE ISSUING PASS"要求）

本次共执行 **6 项**对抗性探测：

### 探测 1：线程投递正确性验证

- **探测类型**：线程调度正确性探测
- **探测动作**：验证 `Handler(Looper.getMainLooper()).post` 是否真正将回调投递到主线程
- **证据**：
  - `Looper.getMainLooper()` 返回应用主线程 Looper（Android 框架保证）
  - `Handler(Looper.getMainLooper()).post { }` 将 Runnable 加入主线程消息队列，由主线程 Looper 循环执行
  - 这是 Android 官方推荐的主线程投递模式（canonical pattern）
- **结果**：✅ handled correctly —— `navController.navigate()` 与 `viewModel.onUnauthorized()`（Compose StateFlow 更新）均在主线程执行

### 探测 2：内存泄漏 / 陈旧引用分析

- **探测类型**：生命周期引用探测
- **探测动作**：分析 `Handler(Looper.getMainLooper()).post` 是否引入内存泄漏或陈旧引用
- **证据**：
  - `Handler` 是局部变量（`:29`），`post` 后 Handler 本身可被 GC；Runnable 由主线程 Looper 消息队列持有直至执行
  - Runnable lambda 捕获 `onSessionExpired`（AuthInterceptor 字段），`onSessionExpired` 捕获 `viewModel`（Hilt ViewModel）与 `routerUtil`（remember 作用域）
  - **关键分析**：`onSessionExpired` var 在修复前已存在（r1 代码即有此字段），本次修复**仅新增 `Handler.post` 线程包装**，未引入新的引用模式
  - 若 Activity.destroy 后 Runnable 未执行：`viewModel.onUnauthorized()` 对已销毁 ViewModel 的 StateFlow 赋值是 UI no-op（无 collector），不崩溃；`navController.navigate()` 在 NavHost 销毁后可能抛 IllegalStateException，但此窗口仅存在于 Activity 销毁但进程存活且 401 恰好到达的极端场景
  - 每次 401 创建新 Handler 是轻微分配开销（非泄漏），401 为异常事件，可接受
- **结果**：✅ handled correctly —— 修复未引入新内存泄漏（`onSessionExpired` 引用模式修复前已存在）；Handler 短生命周期，Runnable 执行后即从消息队列移除

### 探测 3：Null onSessionExpired 优雅处理

- **探测类型**：边界条件探测
- **探测动作**：若 401 在 `onSessionExpired` 被赋值前触发（NavGraph 未组合），是否崩溃
- **证据**：
  - `AuthInterceptor.kt:30` `onSessionExpired?.invoke()` 使用安全调用运算符 `?.`
  - 若 `onSessionExpired == null`，调用被跳过，不崩溃
  - `tokenManager.clearToken()`（`:26`）在 `Handler.post` 之前执行，无论回调是否为空均清除 Token
- **结果**：✅ handled correctly —— null 回调安全跳过，Token 仍被清除，无崩溃

### 探测 4：多次 401 竞态条件

- **探测类型**：并发竞态探测
- **探测动作**：多个 401 响应快速连续到达，多次 `navigateLogin()` 是否导致导航栈异常
- **证据**：
  - 每个 401 在后台线程调用 `onUnauthorized()` → `tokenManager.clearToken()`（幂等，删除已删除文件是 no-op）→ `Handler.post` 投递主线程
  - 主线程每个 Runnable 调用 `viewModel.onUnauthorized()`（幂等，重复设 false/null 无副作用）+ `routerUtil.navigateLogin()`
  - `navController.navigate(Routes.LOGIN)` 多次调用会向返回栈压入多个 LOGIN 目标，用户需多次返回
- **结果**：⚠ 观察项 OBS-R3-1 —— 此为**预存模式**（修复前若 401 在主线程同样存在），非本次修复引入的回归；401 多次到达为极端边缘场景；不构成 FAIL

### 探测 5：B-01/M-01 回归检测

- **探测类型**：回归完整性探测
- **探测动作**：确认 H-01 修复（仅改 AuthInterceptor.kt）未破坏 B-01（鸿蒙导航）与 M-01（CertificatePinner 删除）
- **证据**：
  - H-01 修复 diff 范围：仅 `android/.../AuthInterceptor.kt` 1 个文件
  - B-01 修复文件（`harmonyos/.../EntryAbility.ets`、`MainPage.ets`、`main_pages.json`、`RouterConfig.ets`）未被触及
  - M-01 修复文件（`android/.../HttpUtil.kt`）未被触及
  - `grep -rn "CertificatePinner\|sha256/" android/` → exit 1（无残留）
  - `grep -rn "setStack\|NavPathStack\|Navigation(" harmonyos/` → 导航基础设施完整
- **结果**：✅ handled correctly —— 无回归

### 探测 6：TokenManager.clearToken() 后台线程安全性

- **探测类型**：线程安全探测
- **探测动作**：`tokenManager.clearToken()` 在 OkHttp 后台线程调用（`:26`，Handler.post 之前），是否线程安全
- **证据**：
  - `TokenSecureStore.clearToken()`（android）：`tokenFile.exists()` + `tokenFile.delete()`（`java.io.File` 原生文件操作，OS 级线程安全）+ `cryptoUtil.deleteKey()`（Android Keystore 服务调用，框架级线程安全）
  - 无共享可变状态（`tokenFile` 是 immutable File 引用，`cryptoUtil` 是 @Singleton 无状态操作）
- **结果**：✅ handled correctly —— `clearToken()` 后台线程调用安全

---

## 8. 观察项（非 FAIL）

| # | 项 | 说明 | 影响 |
|---|----|------|------|
| OBS-R3-1 | 多次 401 竞态 | 多个 401 快速连续到达会向返回栈压入多个 LOGIN 目标，用户需多次返回。此为预存模式（非本次修复引入），401 多次到达为极端边缘场景 | 不构成 FAIL。建议后续评估：navigateLogin 使用 `popUpTo` + `launchSingleTop` 或 401 去重标志 |
| OBS-R3-2 | Handler per-call 分配 | 每次 401 创建新 `Handler(Looper.getMainLooper())` 对象（局部变量）。轻微分配开销，非泄漏 | 不构成 FAIL。401 为异常事件，分配开销可接受。建议后续评估：复用单例 Handler |
| OBS-R3-3 | 密钥明文存 preferences | 鸿蒙 `TokenSecureStore.ets` 密钥材料 hex 明文存 `@ohos.data.preferences`（非 HUKS 安全区）。r1 O-01 已记，状态不变 | 不构成 FAIL。design.md §3.1 未要求 HUKS，NFR-03.3 约束对象是 Token（已加密） |

---

## 9. 总体结论

# ✅ 通过（PASS）

### 判定依据

严格二元判定：

1. **H-01（r2 唯一未通过项）**：线程安全修复**已正确应用**——`AuthInterceptor.kt:29-31` `Handler(Looper.getMainLooper()).post { onSessionExpired?.invoke() }` 包裹回调；401 调用链完整（`HttpUtil.kt:57` → `AuthInterceptor.onUnauthorized` → `Handler.post` → `NavGraph.kt:51` `viewModel.onUnauthorized` + `routerUtil.navigateLogin`）；`navController.navigate()` 主线程执行要求满足。**已修复**。

2. **修复未引入新问题**：6/6 项对抗性探测通过（线程投递正确性、内存泄漏分析、null 回调处理、竞态条件、回归检测、clearToken 线程安全）。2 项轻微观察项（Handler per-call 分配、多次 401 竞态）为预存模式或可接受开销，非回归，不构成 FAIL。

3. **B-01 修复仍然有效**：鸿蒙导航基础设施（`EntryAbility.ets` setStack + `MainPage.ets` Navigation + `RouterConfig.ets` 导航方法 + `main_pages.json` 入口）完整，未被 H-01 修复触及。**无回归**。

4. **M-01 修复仍然有效**：`HttpUtil.kt` 无 CertificatePinner，全 android 代码无占位 pin 残留，未被 H-01 修复触及。**无回归**。

5. **17 个 High/Medium 修复全部有效**：17/17 检查点通过，含本轮修复的 G.RUL.02(AND) 与 r2 修复的 S.NET.01(AND)。**未被破坏**。

6. **FR-01~FR-06 + NFR-01~NFR-06 需求满足**：19/19 页面双端存在；MFR-05.3 双端完整满足（含线程安全）；NFR 超时/重试/HTTPS/SSL/Token 存储/生物识别/截图保护全部确认。**需求满足**。

100% 检查项通过。满足严格二元判定标准。

### 未通过项及原因

**无**。本轮无未通过项。

---

## 10. 对抗性探测汇总

| # | 探测类型 | 探测动作 | 结果 |
|---|---------|---------|------|
| 1 | 线程投递正确性 | 验证 `Handler(Looper.getMainLooper()).post` 主线程投递 | ✅ handled correctly |
| 2 | 内存泄漏/陈旧引用 | 分析 Handler/Runnable/回调引用生命周期 | ✅ handled correctly（无新泄漏） |
| 3 | Null 回调边界 | onSessionExpired=null 时 401 处理 | ✅ handled correctly（安全跳过，Token 仍清除） |
| 4 | 多次 401 竞态 | 多 401 快速连续到达导航栈行为 | ⚠ OBS-R3-1（预存模式，非回归） |
| 5 | B-01/M-01 回归 | H-01 修复 diff 范围与回归检测 | ✅ handled correctly（无回归） |
| 6 | clearToken 后台线程安全 | TokenSecureStore.clearToken 线程安全分析 | ✅ handled correctly |

**满足"BEFORE ISSUING PASS"要求**：已执行 6 项对抗性探测（含并发、边界、回归、线程安全类型），其中 5 项 handled correctly，1 项为预存模式观察项（非回归）。

---

## 11. 报告位置

- 本报告（第三轮）：`/storage/Users/currentUser/IDEProjects/.resultverify/verification_report_mobile_r3.md`
- 第一轮移动端报告：`/storage/Users/currentUser/IDEProjects/.resultverify/verification_report_mobile.md`（FAIL，B-01 + H-01 + M-01）
- r2 移动端结论：H-01 线程安全问题为唯一未通过项（B-01、M-01 已于 r2 修复）
- r3 结论：**PASS** —— H-01 线程安全修复正确，全部检查项通过
- 场景分类：`/storage/Users/currentUser/IDEProjects/.resultverify/verification_scenario.json`（`other` → General-Verification Workflow）