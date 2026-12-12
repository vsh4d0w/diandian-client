# 点点记账 · 客户端（Android）

> 点点记账的 Android 客户端：本地优先、离线可用的个人记账 App，配套服务端见独立仓库 `diandian-server`。

---

## 一、概况

| 项目 | 当前值 |
|------|--------|
| 项目名称 | 点点记账 · 客户端 |
| 应用类型 | Android 原生应用（Kotlin + Jetpack Compose） |
| 当前版本 | `v1.6.3`（`versionCode=21`） |
| 包名 | `com.diandian.bookkeeping` |
| Android 配置 | `minSdk 26` / `targetSdk 35` / `compileSdk 35` |
| 本地数据库 | Room |
| 编译产物 | Release APK：`app/build/outputs/apk/release/app-release.apk` |

---

## 二、构建与安装

```bash
# Debug 构建 + 安装到已连接真机（Pixel 3 / serial 89RX0EB54）
./gradlew :app:assembleDebug
adb -s 89RX0EB54 install -r app/build/outputs/apk/debug/app-debug.apk

# Release 构建
./gradlew :app:assembleRelease
```

要求：JDK 17、Android SDK（compileSdk 35）、Gradle 8.11.1（随 wrapper 提供）。

> 客户端不再硬编码服务器地址：首次启动进入「服务器绑定」页填写服务端地址与端口即可（默认指向 `103.236.89.43:9000`）。

---

## 三、模块划分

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
| `feature-sync` | 云同步状态与手动同步 |
| `feature-auth` | 登录与注册 |

---

## 四、技术栈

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

## 五、数据与同步

- 核心表：`bills`、`categories`、`accounts`、`sync_records`，业务表均带 `owner_uid` 做用户隔离。
- 本地始终是第一落点：所有操作先写 Room，再通过同步推送到云端。
- 手动同步页面支持「上传到云端」/「从云端下载」两种整库快照操作（对应服务端 `/api/sync/overwrite-cloud` 与 `/api/sync/restore-local`）。

---

## 六、发版

1. 修改 `app/build.gradle.kts` 的 `versionCode` / `versionName`
2. `./gradlew :app:assembleRelease`
3. 将 APK 与服务端更新元数据 `app-update.json` 发布到服务器（见服务端仓库 `publish_app_update.sh`）
