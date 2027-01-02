# tv_compose · 页面专用工作仓

> 建立：2027-01-01。对应仓库 `shuixiaqingxin/tv_compose`（public，原先 size 0、无分支无提交）。
> 定位：**只做页面**。不管后面用啥方式和方案做页面，都先在这里做；**全部页面完成后**，再回 `shuixiaqingxin/TV` 与已完成的功能对接，避免因为做页面破坏之前的工作成果。

## 1. 当前状态：方案 1 已收口，第一批（顶部壳 + 数据层）已落

- 技术选型：**Compose for TV**（AGP 内置 Kotlin + compose compiler + `androidx.tv:tv-material` / `tv-foundation`）。
- 方案依据：本地工作区的 `页面方案1_owntv样式.md`（R10 收口版）与 `工程参照结论_owntv与557.md`；**借 owntv 的组件层皮肤与页面内形态，不搬 GPLv3 源码、不追它的锁组版本**。
- 两个口径：**自己做数据、跑可用**（本仓自建 Repository，假数据走通交互）；**组件层 C**（库焦点能力做底座 + 自绘四种焦点态皮肤）。锁组一行不动。
- 已完成 §5.0 第一批：顶部一行三件（左上站点 chip ｜ 顶部菜单 ｜ 右上时钟）、焦点两区、▲ 到顶落当前页项、◀ 到 chip 且切完回原菜单项、焦点即切页（120ms 节流）、分层 Back 骨架、300ms 静默窗口、960×540dp 几何令牌、自建 Repository 与站点全 App 联动回显。
- **菜单字感微调**（`5 / 0.1.4`）：仅 `StageNavItem` 的 Text —— `FontWeight.Medium` 加粗一档、未选中项改用专用 `MenuLabelIdle`（近纯白但留一丝亮度差，B 方案）、`letterSpacing` 小负值收紧；**字号 `menuTitleSize` 不动**。`OnSurfaceDim`、时钟、弹层与内容区、胶囊、焦点态、`menuGap` 全部不联动。
- **菜单几何微调**（`4 / 0.1.3`）：确认第一张参照图是 Netflix **电视端** 10-foot UI 后，按「字略收、间距拉开」调一版；先拆出 `menuGap` / `menuTitleSize` 两个专用令牌，`navGap`（弹层项与内容行间距）与 `barTitleSize`（时钟、弹层标题）都不联动。中文项不一步收到 Netflix 比例，避免发糊；选中胶囊、焦点态与所有方案口径不动。
- **顶部菜单观感收口**（`3 / 0.1.2`）：按第一张参照图语汇，未选中四文字项去掉 Surface 圆角底变**纯文字**、独立搜索图标去掉圆形底变**无底纯图标**；选中胶囊、焦点态、排布、时钟与所有已定口径不动。方案 §0.1 本就写死这套语汇，此次是把实现收回方案，不改方案文档。
- **B 层鼠标 / 触摸适配**（应用宝无遥控器、只有鼠标时走通验收）：`stage/StageTapAdapter.kt` 用 `pointerInput + detectTapGestures` 落「单击＝落焦点、双击＝OK 确认」，按控件分区接收输入、不全局吞事件。来路是 5.5.7 的 `GestureDetector`（`onSingleTapConfirmed` → onToggle，`onDoubleTap` → `onKeyCenter`），详见 `工程参照结论_owntv与557.md`。菜单项单击即切页（焦点即切页），站点 chip 与弹层项才需双击确认；点弹层遮罩空白处＝关弹层。
- 后续批次：首页 → 片库 → 直播 → 搜索 → 播放 HUD → 设置；每批装包走一遍遥控器。完成线为候选 B（页面层验完 + 对接接口留好 + 跨页总验收四项），闸门过了才回 `TV` 对接。
- 唯一带过来的永久约束是 `docs/behavior_tv.md` 的**七条 TV 交互行为规格**（D-pad 焦点、长按误触、seek 合并、缓冲前隐藏定位预览、双击开菜单、960×540dp 基准、返回键语义）；layout / theme / 焦点框 / 配色 token 不从旧阶段移植。

## 2. 硬纪律

1. 做页面只动本仓，**不往 `shuixiaqingxin/TV` 推任何页面试验**；页面全部完成后才做功能对接。
2. 已作废的页面阶段内容**不作新方案依据**：旧五页 Compose 界面、9 张草图与视觉参照、形态层判据清单、`TvMetrics.TabSpacing = 24.dp`、「接受 tv-material3 只补间距」、「云端渲染是唯一形态层方案」、探针帧 / Robolectric 比对口径、与页面形态层绑定的攒批关门口径，一律不复活。
3. 云端出 PNG 工具（`03_工具代码/preview-png.yml`）只是保留的可复用能力，**当前未启用**；其探针依赖被作废的 `TvServices` / `TvTheme` / `TvMetrics`，换界面后要用需另改探针段。
4. 凭据只从 `.secrets/github_pat` 读、用环境变量传给脚本；不外传、不贴进对话或文档正文、不写进仓库。
5. 验证按成本分层：能沙盒验的不推 CI；CI 全绿只证明能编译，**不等于真机已验**；完成判据是本地装包实测。
6. **每次改动必升版本号**：推送到 `main` 的任何改动（含纯文档改动）都要同时递增 `ui/build.gradle` 的 `versionCode` 与 `versionName`。应用宝按 `versionCode` 判新包，不升则装上去还是旧版。详见 §3.1。

## 3. 技术栈与锁组

唯一版本源 `gradle/libs.versions.toml`，CI 侧唯一变量在 `.github/workflows/build-apk.yml` 顶部 `env:`；各 `build.gradle` 只写 `libs.xxx` 别名，不写版本号。

| 项 | 值 |
|---|---|
| AGP / 内置 KGP | 9.5.3 / 2.2.10（**不应用 `kotlin-android`**，顶层只声明 compose compiler 插件） |
| Gradle / JDK | 9.9.4 / 17 |
| compileSdk / targetSdk / minSdk | 37 / 37 / 23；Build Tools 36.0.0 |
| Compose BOM | 2025.02.00 |
| `androidx.tv:tv-material` / `tv-foundation` | 1.0.0 |
| activity-compose / navigation-compose | 1.10.0 / 2.8.8 |

注意 `COMPILE_SDK=37.0` 是 SDK Manager 包名后缀（拼 `platforms;android-37.0`），与 `compileSdk = "37"` 这个 Gradle 整数不是一回事，别合并。

### 3.1 应用版本号纪律（2027-01-02 立）

> 依赖锁组在 `gradle/libs.versions.toml`；**应用版本号在 `ui/build.gradle` 的 `defaultConfig`**，两者不相干，别把 versionCode 塞进锁组。

| 项 | 规则 |
|---|---|
| 位置 | `ui/build.gradle` → `android.defaultConfig.versionCode` / `versionName` |
| 何时升 | **每次推送到 `main` 的改动都升**，包括纯文档改动；不做「是否影响 APK」的判断，避免漏升 |
| 怎么升 | `versionCode` +1；`versionName` 末位同步（`0.1.1` → `0.1.2` …），与 code 一一对应 |
| 为什么 | 应用宝按 `versionCode` 判新包，不升则装上去还是旧版，前面所有改动都白验 |
| 当前值 | **5 / `0.1.4`** |

**补账**：建仓 `13bb2fb`、第一批 `d938cb8`、修正 `7e7070b`、B 层适配 `6353b52` 全部停在 `1 / 0.1.0`，所以应用宝里装到的仍是旧版；2027-01-02 补升 `2 / 0.1.1`（含顶部壳 + B 层鼠标适配全部改动），菜单收成参照图升 `3 / 0.1.2`，「菜单字略收、间距拉开」升 `4 / 0.1.3`，本批「字感三件套」升 `5 / 0.1.4`。**此后每批提交前先升版本号再推**，CI 出的 APK 才能被应用宝识别为新包。

## 4. 结构

```
settings.gradle / build.gradle / gradle.properties
gradle/libs.versions.toml         唯一版本源
ui/                               application 模块（模块名对齐旧功能仓，便于日后对接）
  build.gradle
  src/main/AndroidManifest.xml
  src/main/java/dev/fongmi/ui/tv/
    MainActivity.kt       入口，挂 shell/TvApp
    data/AppRepository.kt 自建数据层：站点 / 加载态 / 播放状态口径
    stage/                组件层 C：设计令牌、四态自绘皮肤、焦点守卫、B 层鼠标适配、第一批组件
    shell/                壳状态、顶部一行、根装配与分层 Back
  src/main/res/values/strings.xml
docs/behavior_tv.md              七条行为规格（永久件副本）
.github/workflows/build-apk.yml  push / workflow_dispatch 出 debug APK
```

`applicationId` 取 `dev.fongmi.tv.pages`，与旧功能仓的 `dev.fongmi.tv` 分开，避免两个 debug 包覆盖安装冲突；`namespace` 与源码包 `dev.fongmi.ui(.tv)` 已对齐旧工程 `ui` 模块，**全部页面完成回 TV 对接时**再把 applicationId 与四层接线收口过去。

## 5. 怎么验

- 沙盒无 Android SDK / Gradle 编译链，不能本地 `assemble`；`on: push` 触发 GitHub Actions：`sdkmanager` 现拉 `platforms;android-37.0` + `build-tools;36.0.0` → `gradle :ui:assembleDebug` → 上传 `fongmi-tv-pages-debug`。
- 首次出包就是这条 Compose 编译链的判官，红了按 workflow 的「失败日志 artifact 名带首个错误行」通道定位，只改接线不改方案。
- 真机行为（七条行为规格、D-pad、焦点态等）要等界面方案定了、本地装包实测，CI 全绿不替代。
- 应用宝只有鼠标时按 B 层口径走：单击落焦点（菜单项单击即切页）、双击＝OK 确认（站点 chip 开弹层、弹层项选站点）、点遮罩空白处关弹层；这是**新增的验收口径**，不替代遥控器那遍 D-pad / ▲ / ◀ / Back 验证。
- **装包前先确认 `versionCode` 已升**（§3.1）：应用宝按它判新包，版本号没升时看到的仍是旧界面，别误判成改动没生效。

## 6. 明确不做

不接四层功能工程（`core` / `business` / `deps`）、不接菜妮丝接口与播放链路、不搬旧仓任何源码、不复活 B5 丢弃件与私有协议兼容、不复活旧草图与形态层判据；**不搬 owntv 的 GPLv3 composable 源码、不引它的 Core 依赖、不实现它实机页面右侧的「未配置源」胶囊 / 日期 / 状态簇、不做左侧竖条与玻璃模糊**。功能成果仍在 `shuixiaqingxin/TV` 的 `main`（`6253ad4`，0.0.25 已验回归基线），本仓一次都没碰过它。
