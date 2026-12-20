# 点点记账 · 客户端（Android）

> 点点记账的 Android 客户端：本地优先、离线可用的个人记账 App，配套服务端见独立仓库 `diandian-server`。
> 本 README 同时是**客户端项目现状**的唯一说明处（变更时同步更新，见同级《开发计划》）。

---

## 一、概况

| 项目 | 当前值 |
|------|--------|
| 项目名称 | 点点记账 · 客户端 |
| 应用类型 | Android 原生应用（Kotlin + Jetpack Compose） |
| 当前版本 | `v1.7.3`（`versionCode=26`） |
| 包名 | `com.diandian.bookkeeping` |
| Android 配置 | `minSdk 26` / `targetSdk 35` / `compileSdk 35` |
| 本地数据库 | Room `version=9` |
| 编译产物 | Release APK：`app/build/outputs/apk/release/app-release.apk` |

---

## 二、项目现状（截至 2026-12-17）

### 2.1 现状快照

| 维度 | 当前状态 |
|------|--------|
| 版本 | `v1.7.3`（versionCode=26） |
| 架构 | `app` + 11 个 `feature` + 6 个 `core` 多模块 |
| 本地数据库 | Room `version=10`（新增实体/评价/ai_cache 表结构，M1-04） |
| 统计 | 客户端 Room 本地聚合 |
| 云同步 | WorkManager 自动增量同步；高级操作可手工覆盖云端或恢复本机（仅用于纠偏） |
| 服务器地址 | 在「设置 → 云同步」页手动填写 IP 和端口，默认未配置 |
| 测试机 | Pixel 3 / Android 12(API 31) / arm64 / 1080×2160 / 3.5GB / 未 root |
| 构建产物 | Release APK：`app/build/outputs/apk/release/app-release.apk`（已签名，6.7 MB，M6-04） |

### 2.2 已具备能力

- 支出、收入、转账三类账单的新增 / 编辑 / 删除 / 详情。
- 账单页：月度概览（纯色卡、收入/结余摘要，背景为一刻记账同款浅橄榄黄 `#E4EE95`）、按日分组、月份切换；日期标题单行、账户信息并入账单副标题。
- 资产页：纯色概览（净资产、总资产、总负债，背景同 `#E4EE95`）、精简账户列表；点进账户查看相关账单，并支持按备注、分类、标签关键词搜索。
- 统计页：月/年、支出/收入切换，指标概览、收支趋势、分类排行、标签排行（本地聚合，界面已精简）；分类/标签排行条统一为「橄榄绿」10 档明度渐变配色（v1.7.3 起）。
- 分类、账户自定义 CRUD，默认分类初始化；分类管理页一级分类默认收起，二级分类展开后显示，编辑/排序/删除收进「更多」菜单，编辑弹窗层级用下拉选择。
- 关键词搜索、主题/配色（仅「橄榄绿」一套，v1.7.2 起）、关于页、应用更新。
- CSV 导入导出。
- 注册、登录、按用户隔离本地数据（`owner_uid`）、自动增量云同步；高级操作可手工覆盖云端或恢复本机（仅用于纠偏）。
- 登录后 access token 过期收到 401 时，客户端自动用 refresh token 刷新并重试原请求（刷新失败则回落本地模式，等同退出登录）。
- 打开即进入记账页；纯本地使用无需注册登录；「设置 → 云同步」页手动填写服务器 IP 和端口后，登录/注册与云同步才访问服务器。
- 商家库：按名称或别名搜索商家（300ms 防抖、显示匹配总数并可清空，空态有热门词引导）；商家卡片展示人均、地址、品类与标签，详情页展示评分/评价数/人均与用户评价。记账页支持搜索并关联商家、选择餐段与用餐人数（`feature-entity`，M2-03）。
- 评价：商家详情页可写评价（1–5 星、内容、标签），展示平均分/评价数/人均/Top 标签（M2-04）。
- 群体分析：按城市、月份、餐段、价格带查看匿名聚合的「分类偏好 TOP」和「商家偏好 TOP」（`feature-insight`，M4）；样本少于 20 用户或 50 笔时不展示，商家榜可点进商家详情。

### 2.3 已知瓶颈 / 待改造

| 方面 | 现状 | 影响 | 改进方向（对应阶段） |
|------|------|------|----------------------|
| `Bill` 模型 | 已增加 `entityId/mealType/partySize/city/scene` 5 个可空字段（M1-04） | 已可挂实体/餐段/城市（UI 待 M2） | —— |
| Room | 已升 `version=10` + `MIGRATION_9_10`（M1-04），含实体/评价/缓存表结构 | 已具备离线承接实体与评价的基础 | —— |
| 统计 | 在客户端 Room 聚合 | 无法跨用户统计，大数据量卡顿 | 改服务端分析接口 + 客户端展示（M3–M4） |
| 实体 / 洞察 | `feature-entity` 商家搜索/详情/评价与 `feature-insight` 群体分析均已实现并优化 | 可查看商家档案/评价与同城匿名偏好排行 | —— |
| 云同步 | 自动增量同步 + 高级整端覆盖/恢复 | 已上线 | —— |

### 2.4 迁移进度

- 当前处于 **M7 收尾**：M1～M5 全部完成；M6-01 压测、M6-02 部署、M6-04 安全与 Release 已完成，M6-03 截图与论文初稿完成；`v1.7.2` 仅保留「橄榄绿」一套主题配色，`v1.7.3`（`versionCode=26`）在此基础上新增 401 自动刷新 access token、统计排行橄榄绿 10 档配色、账单/资产概览纯色背景，均已发布到服务器（`/download/app-release.apk`）；M7-01 论文已定稿（82 页，第二轮评审 P0/P1 已整改），M7-02 导师审阅/PPT；M7-03 第 3 轮文档级演练完成，现场彩排与设备检查待进行；M7-04 答辩材料归档清单 `docs/答辩材料归档清单-m7-04.md` 与最终验收记录 `docs/最终验收记录-m7-04.md` 已就绪。
- 任务书口径对齐：客户端网络栈实际为 **Retrofit + OkHttp + Gson**（任务书原文写 Ktor Client）；AI 报告/推荐页未接入客户端（服务端 FastAPI 接口已可用）。
- 逐步执行计划与整体进度见同级 `开发计划.md`；每推进一步会同步更新本 README 的「项目现状」。

---

## 三、构建与安装

```bash
# Debug 构建 + 安装到已连接真机（Pixel 3 / serial 89RX0EB54）
./gradlew :app:assembleDebug
adb -s 89RX0EB54 install -r app/build/outputs/apk/debug/app-debug.apk

# Release 构建
./gradlew :app:assembleRelease
```

要求：JDK 17、Android SDK（compileSdk 35）、Gradle 8.11.1（随 wrapper 提供）。

> 客户端不内置服务器地址：在「设置 → 云同步」页手动填写服务器 IP 和端口，保存后用于登录/注册与云同步。

---

## 四、模块划分

| 模块 | 职责 |
|------|------|
| `app` | 入口、导航、顶层页面壳层、启动初始化 |
| `core-common` | 日期、金额、通用结果封装 |
| `core-model` | Bill / Category / Account / Sync 等领域模型 |
| `core-ui` | 主题、共享骨架、金额展示、图标映射、空状态 |
| `core-database` | Room 数据库、DAO、Migration、默认分类初始化 |
| `core-network` | API 定义、DTO、TokenProvider |
| `core-data` | Repository、用户偏好、同步管理、WorkManager |
| `feature-home` | 首页账单总览与列表 |
| `feature-bill` | 记一笔、编辑账单、账单详情 |
| `feature-asset` | 资产总览与账户相关账单 |
| `feature-statistics` | 统计图表与年度汇总 |
| `feature-search` | 关键词搜索账单 |
| `feature-settings` | 主题、导入导出、关于、用户资料 |
| `feature-account` | 账户管理 |
| `feature-category` | 分类管理 |
| `feature-sync` | 云同步状态与高级操作 |
| `feature-auth` | 登录与注册 |
| `feature-entity` | 实体搜索/详情/评价（M2 已实现） |
| `feature-insight` | 群体洞察（M4 已实现）；AI 报告/推荐页未接入（AI 服务接口可用） |

---

## 五、技术栈

| 层面 | 方案 |
|------|------|
| 语言 | Kotlin |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM + 多模块 |
| 导航 | Navigation Compose |
| 依赖注入 | Hilt |
| 本地存储 | Room + DataStore |
| 网络 | Retrofit + OkHttp + Gson |
| 异步 | Coroutines + Flow |
| 后台任务 | WorkManager |
| 图表 | Vico |
| 构建 | Gradle Kotlin DSL + Version Catalog |

---

## 六、数据与同步

- 核心表：`bills`、`categories`、`accounts`、`sync_records`，业务表均带 `owner_uid` 做用户隔离；规划新增实体/评价表（Room v10）。
- 本地始终是第一落点：所有操作先写 Room，再通过同步推送到云端。
- 云同步由 WorkManager 自动执行，自动判断上传、拉取或合并；「云同步」页不提供手动同步按钮，仅保留「用本机覆盖云端」和「从云端恢复本机」两种高级操作。

---

## 七、发版

1. 修改 `app/build.gradle.kts` 的 `versionCode` / `versionName`
2. `./gradlew :app:assembleRelease`
3. 将 APK 与服务端更新元数据 `app-update.json` 发布到服务器（见服务端仓库 `publish_app_update.sh`）

---

## 八、账单 CSV 导入导出格式

- 文件为 UTF-8 编码（导出带 BOM），首行为表头，列顺序可调（按列名匹配）。
- 标准 13 列：`日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支,消费场景,餐段,人数,城市,实体ID`。
- 必填列为 `日期、类型、分类、账户、金额(元)`（表头必须存在）：`日期` 用 `yyyy-MM-dd` 或 `yyyy-MM-dd HH:mm`；`类型` 为 支出/收入/转账；转账的 `分类` 可为空、必须填 `目标账户` 且不能与 `账户` 相同；`金额(元)` 是正的十进制，最多两位小数。
- 其余列可缺省：`备注`（含逗号/引号/换行时用双引号包裹）；`不计入收支` 可填 是/否；`餐段` 可填 早餐/午餐/晚餐/夜宵（或 1–4）；`人数` 1–999；`实体ID` 为正整数。
- 账户按名称匹配，不存在时自动创建（初始余额 0）；导入前先完整校验，任一行有错则不写入并提示所有行号。重复记录（全部字段相同）自动跳过。

```csv
日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支,消费场景,餐段,人数,城市,实体ID
2026-05-01 09:30,支出,餐饮,现金,,18.50,午餐,否,堂食,1,1,北京,
2026-05-01 18:00,收入,工资,银行卡,,8000.00,,否,,,,,
2026-05-02 12:00,转账,,银行卡,现金,500.00,,否,,,,,
```
