# 啊对对队 · 代码审查与问题清单

- **审查日期**：2026-11-19
- **审查范围**：`origin/master`（`13795e9`，已包含除 `sw` 外所有成员分支）+ `origin/sw`（`1b6483f`）
- **审查方式**：拉取全部远程分支 → 对比各分支与 master → 静态审查前后端代码 → 在临时 worktree 中执行前端测试与构建
- **说明**：本机没有 JDK/Maven，后端问题为静态审查结论（均有明确代码依据），未执行 `mvn test`

> **2026-11-19 20:29 动态更新**
> `origin/wx` 新推送了 `f81e82a`（"补齐打卡列表与音瓶回复接口，全面对齐前端联调规范"），内容包括：
> - 新增 `CheckIn` / `Bottle` / `BottleReply` 实体、Mapper、`EmotionService` 和数据库表；
> - 打卡/音瓶接口改为从 JWT 的 `sub` 取 userId，`WebConfig` 不再放行业务接口；
> - 打卡提交字段为 `emotionTag` + 必填 `content`；新增 `GET /api/checkin/list`；
> - 音瓶回复改为 `POST /api/checkin/bottle/reply`，新增 `GET /api/checkin/bottle/replies`。
>
> 该提交**尚未合入 master**。合入后，M3-01/M3-02/M3-04/M3-05/M3-06 和音瓶回复问题会被解决；同时前端必须携带 Token，打卡请求要使用 `emotionTag`，`content` 不能为空。

---

## 一、结论摘要

页面 UI 基本齐全，前端可以正常构建，但**三条核心链路（音瓶、打卡、注册 + Token）在集成后是断的**，属于"能构建、不能联调"的状态。

除 `sw` 外，其他成员分支都已合入 master，因此以 master 为准审查即可覆盖全员代码。

**必须先修的 5 件事（按影响排序）：**

1. 统一接口契约（路径 + 字段 + userId 来源）
2. 修 `EmotionController` 的 NPE（不修的话打卡功能基本不可用）
3. 音瓶前端路径改到后端的 `/checkin/bottle/*`
4. `src/api/request.js` 补 Token
5. 注册页接真接口 + 登录字段改成 `res.data.user`

---

## 二、验证结果

| 项目 | 命令 | 结果 |
|---|---|---|
| master 依赖安装 | `npm ci` | ✅ 通过（116 packages） |
| master 前端测试 | `npm run test` | ✅ 3/3 通过（仅路由源码文本断言） |
| master 前端构建 | `npm run build` | ✅ 通过，仅 Report 单包 1.03MB 警告 |
| sw 前端构建 | `npm run build` | ✅ 通过（706 modules） |
| sw 前端测试 | `npm run test` | ❌ `Missing script: "test"` |
| 后端测试 | `mvn test` | ⚠️ 未执行（本机无 JDK/Maven） |

---

## 三、P0 阻断性问题

### P0-01 音瓶前后端接口路径完全对不上

- **位置**
  - 前端：`src/api/bottle.js:7`、`src/api/receive.js:7,17` → `/api/member3/bottle/drop|draw`
  - 后端：`backend/src/main/java/com/right3/controller/EmotionController.java:10,54,65` → `/api/checkin/bottle/drop|draw`
  - 鉴权：`backend/src/main/java/com/right3/config/WebConfig.java:26-30` 只放行 `/api/checkin/**`
- **表现**：`/api/member3/**` 先被 `AuthInterceptor` 拦截返回 401；即使带 token，后端也没有该映射，返回 404。投递页、接收页点击后只会提示失败。
- **原因**：提交 `87b4c60`（"全面对齐前端规范"）把 `Member3Controller` 改名迁移为 `/api/checkin`，但成员4前端未同步修改。
- **修复**
  - 最小方案：前端改为 `/checkin/bottle/drop`、`/checkin/bottle/draw`（`request.js` 的 baseURL 已是 `/api`）。
  - 推荐方案：后端新增 `BottleController`，路径 `/api/bottles/drop|draw`，统一从 JWT 取 userId；前端同步修改，并写入接口文档。

### P0-02 打卡接口必然 NPE，全站只有第一次打卡能成功

- **位置**：`backend/src/main/java/com/right3/controller/EmotionController.java:22-27,44`
- **过程**
  ```java
  String userId = String.valueOf(request.get("userId")); // master 前端不传 → "null"
  // 但没有 body.put("userId", ...)，记录里根本没有 userId 字段
  ...
  if (record.get("userId").equals(userId)) // 第二次请求 → NullPointerException → 500
  ```
- **表现**：第一个人第一次打卡成功后，之后任何人提交打卡或调用 `/api/checkin/list` 都会 500；所有记录也没有归属用户。
- **根因**：`src/views/Checkin.vue:58-65` 只提交 `{ mood, content }`，没有 userId。
- **修复**
  - 推荐：后端从 JWT 取用户 id，并在写入前 `body.put("userId", uid)` 回写；去掉 `WebConfig` 对 `/api/checkin/**` 的整体放行。
  - 临时：前端补 `userId`，后端判空并回写，同时把比较改成 `userId.equals(record.get("userId"))`（null 安全）。

### P0-03 注册页是模拟实现，没有调用后端

- **位置**：`src/views/Register.vue:58-64`
- **表现**：使用 `setTimeout` + `alert('模拟注册成功')`，`src/api/auth.js` 中的 `register()` 从未被调用。
- **附带问题**：前端密码校验 ≥6 位（`Register.vue:49`），后端要求 8-32 位、用户名需匹配 `^[a-zA-Z][a-zA-Z0-9_]{2,19}$`（`RegisterRequest.java:15-21`）。即使接上接口，用户按前端提示输入 6 位密码也会失败。
- **修复**：调用 `register()`，按后端规则校验，并在 `catch` 中展示 `err.response?.data?.message`。

### P0-04 Axios 请求拦截器为空，Token 从未发送

- **位置**：`src/api/request.js:8-10`
- **表现**
  ```js
  service.interceptors.request.use(config => {
    return config // 没有 Authorization
  })
  ```
- **影响**：登录拿到的 token 全程未使用；`/api/users/**`、`/api/auth/me` 等受保护接口全部 401。若按 P0-01/P0-02 把音瓶、打卡纳入鉴权，它们也会一起 401。
- **修复**：请求拦截器读取 `localStorage.getItem('token')` 并设置 `Bearer`；响应拦截器遇到 401 时清理本地状态并跳转登录页。

### P0-05 登录返回字段读错，刷新后用户身份丢失

- **位置**：`src/views/Login.vue:59`、`src/stores/user.js:10-14`（master）
- **表现**
  - 前端读 `res.data.userInfo`，后端 `LoginVO.java:11` 返回的是 `data.user`，因此 `userInfo` 永远是 `undefined`，只能走兜底 `{ username }`。
  - master 的 store 只持久化 token，不持久化 userInfo；刷新后 `userInfo = {}`，音瓶/打卡的 userId 变成 `'guest'`，刷新前后数据对不上。
  - `Login.vue:65-67` 的 `catch` 只 `console.error`，登录失败时用户看不到任何提示。
- **修复**
  - `userStore.setLoginInfo(res.data.token, res.data.user || { username: form.username })`
  - 持久化 userInfo（`sw` 分支已实现，合并时保留）
  - 登录失败展示后端 `message`

---

## 四、成员问题清单

### 成员1：后端基础与用户鉴权

**结论：自己负责的代码没有阻断性 bug，完成度最高。**

| 编号 | 级别 | 问题 | 位置 |
|---|---|---|---|
| M1-01 | P1 | `WebConfig` 整体放行 `/api/checkin/**`，打卡列表、音瓶投递/抽取全部无需登录，可被伪造 userId | `WebConfig.java:26-30` |
| M1-02 | P2 | 鉴权体系"空转"：`AuthInterceptor`、`JwtService`、`/api/auth/me` 完整，但前端不发 token，`/me` 从未被调用，前端拿不到可靠用户 id | 前后端协作 |
| M1-03 | P2 | JWT 2 小时过期，无刷新/注销机制，前端无 401 自动跳登录 | `JwtService` / 前端 |

> M1-01 的放行是成员3联调提交（`5abf3b1`）带入的，但文件归成员1维护，需要一起调整。

### 成员2：前端基础、登录注册、Axios 封装

| 编号 | 级别 | 问题 | 位置 |
|---|---|---|---|
| M2-01 | P0 | 注册页未调用后端，`setTimeout` 模拟成功 | `Register.vue:58-64` |
| M2-02 | P0 | 请求拦截器为空，未附加 `Authorization` | `api/request.js:8-10` |
| M2-03 | P0 | 登录读 `res.data.userInfo`，后端字段是 `data.user` | `Login.vue:59` |
| M2-04 | P1 | 登录失败只 `console.error`，用户无提示 | `Login.vue:65-67` |
| M2-05 | P1 | 密码/用户名校验规则与后端不一致（6 位 vs 8-32 位 + 正则） | `Register.vue:49` / `RegisterRequest.java:15-21` |
| M2-06 | P1 | master 的 Pinia 不持久化 userInfo，刷新后 userId 变成 `guest` | `stores/user.js:10-14` |
| M2-07 | P2 | 路由守卫只判断 token 是否存在，不校验过期 | `router/index.js:55-62` |
| M2-08 | P3 | 登录/注册页颜色写死 `#7eb29e`，未使用全局 CSS 变量 | `Login.vue` / `Register.vue` |

### 成员3：后端打卡、音瓶、随机匹配

| 编号 | 级别 | 问题 | 位置 |
|---|---|---|---|
| M3-01 | P0 | 打卡防重/列表对缺失 userId 的记录调用 `.equals()`，必现 NPE；全站只有第一次打卡能成功 | `EmotionController.java:22-27,44` |
| M3-02 | P0 | 未实现 CheckIn/Bottle 实体类、Mapper、数据库操作，全部是内存 `ArrayList` | `EmotionController.java:14-15` |
| M3-03 | P0 | 接口路径与成员4、成员5前端都不一致（`/api/checkin` vs `/api/member3`） | `EmotionController.java:10,54,65` |
| M3-04 | P1 | userId 完全信任请求体，且接口被放行，可伪造任意用户 | `EmotionController.java:22,69` |
| M3-05 | P1 | `ArrayList` 非线程安全；抽瓶"先查后改"非原子，并发可能重复抽取同一瓶子 | `EmotionController.java:14-15,67-85` |
| M3-06 | P1 | 没有打卡聚合查询；`/list` 只是按 userId 过滤 | `EmotionController.java:40-49` |
| M3-07 | P2 | `Result.ok("打卡成功")` 把文案放进 `data`，`message` 固定为"操作成功" | `EmotionController.java:34,59` |
| M3-08 | P2 | 字段名不统一：master 打卡页用 `mood`，音瓶/成员5用 `emotion` | `Checkin.vue` / `Bottle.vue` |
| M3-09 | P2 | 类名 `EmotionController` 却同时管理打卡和音瓶，路由挂在 `/api/checkin` 下，结构混乱 | `EmotionController.java` |
| M3-10 | P3 | 类级 `@CrossOrigin` 允许所有来源（开发期可接受） | `EmotionController.java:8` |

### 成员4：音瓶投递页、接收页

| 编号 | 级别 | 问题 | 位置 |
|---|---|---|---|
| M4-01 | P0 | 音瓶接口路径写错，投递/捞取/回投全部 401/404，功能完全不可用 | `api/bottle.js:7`、`api/receive.js:7,17` |
| M4-02 | P1 | 投递页 `placeholder` 使用 mustache，会原样显示 `{{ MAX_LEN }}` | `Bottle.vue:19` |
| M4-03 | P1 | 任务要求的"抽签动画"未实现，只有静态"正在打捞…" | `Receive.vue:10-20` |
| M4-04 | P1 | "回投"是假实现：后端无回复接口，预制回复被当成新音瓶投回海里，`replyTo` 后端未处理，原投递者收不到回复 | `api/receive.js:13-20`、`Receive.vue:122-143` |
| M4-05 | P1 | userId 依赖 `userInfo.id ?? username`，成员2登录字段错误或刷新后变成 `guest`，可能捞到自己的瓶子 | `Bottle.vue:88-91`、`Receive.vue:92-95` |
| M4-06 | P2 | 捞取按钮没有 `:disabled="isDrawing"`，快速双击可能发两次请求 | `Receive.vue:13,52` |

### 成员5（sw 分支）：打卡、周报、海报

| 编号 | 级别 | 问题 | 位置 |
|---|---|---|---|
| M5-01 | P0 | `sw` 未合入 master，master 上仍是旧版 Checkin/Report（mock 数据、5 个情绪、海报仅 alert） | 分支状态 |
| M5-02 | P0 | 打卡接口路径过期：调 `/member3/checkin`，后端已迁移为 `/api/checkin/submit` | `src/api/checkin.js:7` |
| M5-03 | P1 | `sw` 的 App.vue 让 TabBar 常驻，登录/注册页会露出底部导航（master 已用 `hideTabBar` 修复） | `src/App.vue:3` |
| M5-04 | P1 | `sw` 的路由缺少 `{ path: '/', redirect: '/home' }` 和登录/注册的 `hideTabBar`，根路径空白 | `src/router/index.js` |
| M5-05 | P1 | `sw` 的 package.json 缺 `test` 脚本和 vitest，CI 会 `Missing script: "test"`；echarts 版本与 master 分叉 | `package.json` |
| M5-06 | P1 | 打卡历史只存 localStorage，未使用后端 `/api/checkin/list`，换浏览器/清缓存即丢失 | `src/utils/checkin.js` |
| M5-07 | P2 | userId 依赖 `userInfo`，会被成员2登录字段错误连带；刷新后可能变成 `guest` | `Checkin.vue` / `Report.vue` / `Review.vue` |
| M5-08 | P3 | `utils/checkin.js:6` 注释仍写着后端是 `/api/member3/checkin`，已过期 | `src/utils/checkin.js:6` |

### 成员6：公共组件、CI/CD、测试

| 编号 | 级别 | 问题 | 位置 |
|---|---|---|---|
| M6-01 | P1 | TabBar 只有首页和音瓶，`/checkin`、`/report` 仍被注释，成员5页面从导航进不去 | `TabBar.vue:19-24` |
| M6-02 | P2 | `HealingModal` 已实现但全项目无人使用，成员2/4/5 仍在用原生 `alert` | `src/components/HealingModal.vue` |
| M6-03 | P1 | 测试太浅，只对路由源码做字符串断言，抓不到路径错误、NPE、假注册等问题 | `tests/router.test.js:14-29` |
| M6-04 | P2 | CI 与分支状态脱节：`sw` 没有 `test` 脚本，直接跑会失败；Gitee Go 使用 GitHub Actions 语法，需确认实际可执行 | `.github/workflows/ci.yml`、`.workflow/ci.yml` |
| M6-05 | P2 | 仓库遗留 `src/utils` gitlink（`160000 commit 3df72ce`），`.gitmodules` 已删，新克隆得到空目录 | master |
| M6-06 | P3 | 全局 CSS 变量定义完整，但 Login/Register 和旧版 Checkin/Report 仍写死颜色，主题不统一 | `variables.css` / 相关页面 |
| M6-07 | P2 | 后端没有 checkin/bottle 的测试，只有用户/鉴权测试 | `backend/src/test` |

---

## 五、跨成员共同问题

1. **没有接口契约/联调清单**：同一功能出现 `/member3`、`/api/checkin`、`/checkin` 三种路径，字段有 `mood`/`emotion` 两套。
2. **userId 有两套方案并存**："前端传"和"JWT 取"谁都没统一。
3. **合并顺序没人管**：后端重构（`87b4c60`）合了，但成员4/5 的前端没跟着改；成员5 的最新代码又停在旧接口上。

---

## 六、sw 合并 master 检查清单

1. `src/App.vue`：保留 master 的 `v-if="!route.meta.hideTabBar"` + `useRoute()`。
2. `src/router/index.js`：保留 master 的 `/` 重定向和 `hideTabBar: true`，再合并 `/review` 路由。
3. `src/components/TabBar.vue`：保留 `sw` 的 4 个 tab（master 只有 2 个）。
4. `package.json` / lock：保留 master 的 `"test": "vitest run"` 和 `vitest`，统一 echarts 版本后重新生成 lock。
5. `src/utils`：确认合并结果是真实文件目录，不是子模块引用。
6. `src/api/checkin.js`：把 `/member3/checkin` 改为 `/checkin/submit`。
7. `src/stores/user.js`：保留 `sw` 的 userInfo 持久化版本。

```bash
git fetch origin
git merge origin/master
# 按上面 7 条解冲突
npm ci && npm run test && npm run build
```

---

## 七、建议修复顺序

1. **全组统一接口契约**：打卡 `/api/checkin/submit`；音瓶建议 `/api/bottles/*`；字段统一 `emotion`；身份统一从 JWT 取。
2. `request.js` 补 Token 与 401 处理（成员2）。
3. 后端修 NPE + 从 JWT 取 userId（成员3），去掉 `/api/checkin/**` 整体放行（成员1）。
4. 音瓶前端路径对齐（成员4）。
5. 注册页接真接口 + 密码规则对齐（成员2）。
6. 登录字段 `res.data.user` + userInfo 持久化（成员2），合并时保留成员5 store。
7. 后端补 CheckIn/Bottle 实体、Mapper、建表（成员3）。
8. TabBar / placeholder / 抽签动画 / 公共弹窗替换 alert（成员4/5/6）。
9. 合并 `sw`，执行 `npm ci && npm test && npm run build` 并做一次真实联调。

---

## 八、复现与验证命令

```bash
# 分支状态
git fetch --all --prune
git log --all --oneline --graph --decorate -40

# 前端
npm ci
npm run test
npm run build

# 后端（需要 JDK 21 + Maven）
cd backend
mvn -B clean package
```

**关键接口对照**

| 功能 | 前端调用 | 后端实际 | 结果 |
|---|---|---|---|
| 登录 | `POST /api/auth/login` | `POST /api/auth/login` | ✅ |
| 注册 | 未调用 | `POST /api/auth/register` | ❌ 模拟实现 |
| 打卡 | master：`POST /api/checkin/submit`（无 userId） | `POST /api/checkin/submit` | ⚠️ 首次成功，之后 500 |
| 打卡 | sw：`POST /api/member3/checkin` | `POST /api/checkin/submit` | ❌ 401/404 |
| 投递音瓶 | `POST /api/member3/bottle/drop` | `POST /api/checkin/bottle/drop` | ❌ 401/404 |
| 捞取音瓶 | `GET /api/member3/bottle/draw` | `GET /api/checkin/bottle/draw` | ❌ 401/404 |
