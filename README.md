# tv_compose · 页面专用工作仓

> 建立：2027-01-01。对应仓库 `shuixiaqingxin/tv_compose`（public，原先 size 0、无分支无提交）。
> 定位：**只做页面**。不管后面用啥方式和方案做页面，都先在这里做；**全部页面完成后**，再回 `shuixiaqingxin/TV` 与已完成的功能对接，避免因为做页面破坏之前的工作成果。

## 1. 当前状态：工程骨架，方案未定

- 技术选型已定：**Compose for TV**（AGP 内置 Kotlin + compose compiler + `androidx.tv:tv-material` / `tv-foundation`）。
- **新界面目标、页结构、导航、主题配色、焦点系统、形态判据、工作方法尚未确定**，本仓不预设，也不自动开工做界面。
- 仓内只有一个空白起点 `ui/src/main/java/dev/fongmi/ui/tv/MainActivity.kt`：能装能开、能验编译链，没有任何页面形态。
- 唯一带过来的永久约束是 `docs/behavior_tv.md` 的**七条 TV 交互行为规格**（D-pad 焦点、长按误触、seek 合并、缓冲前隐藏定位预览、双击开菜单、960×540dp 基准、返回键语义）；页面全重做只带行为过去，不带 layout / theme / 焦点框 / 配色 token。

## 2. 硬纪律

1. 做页面只动本仓，**不往 `shuixiaqingxin/TV` 推任何页面试验**；页面全部完成后才做功能对接。
2. 已作废的页面阶段内容**不作新方案依据**：旧五页 Compose 界面、9 张草图与视觉参照、形态层判据清单、`TvMetrics.TabSpacing = 24.dp`、「接受 tv-material3 只补间距」、「云端渲染是唯一形态层方案」、探针帧 / Robolectric 比对口径、与页面形态层绑定的攒批关门口径，一律不复活。
3. 云端出 PNG 工具（`03_工具代码/preview-png.yml`）只是保留的可复用能力，**当前未启用**；其探针依赖被作废的 `TvServices` / `TvTheme` / `TvMetrics`，换界面后要用需另改探针段。
4. 凭据只从 `.secrets/github_pat` 读、用环境变量传给脚本；不外传、不贴进对话或文档正文、不写进仓库。
5. 验证按成本分层：能沙盒验的不推 CI；CI 全绿只证明能编译，**不等于真机已验**；完成判据是本地装包实测。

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

## 4. 结构

```
settings.gradle / build.gradle / gradle.properties
gradle/libs.versions.toml         唯一版本源
ui/                               application 模块（模块名对齐旧功能仓，便于日后对接）
  build.gradle
  src/main/AndroidManifest.xml
  src/main/java/dev/fongmi/ui/tv/MainActivity.kt   空白起点
  src/main/res/values/strings.xml
docs/behavior_tv.md              七条行为规格（永久件副本）
.github/workflows/build-apk.yml  push / workflow_dispatch 出 debug APK
```

`applicationId` 取 `dev.fongmi.tv.pages`，与旧功能仓的 `dev.fongmi.tv` 分开，避免两个 debug 包覆盖安装冲突；`namespace` 与源码包 `dev.fongmi.ui(.tv)` 已对齐旧工程 `ui` 模块，**全部页面完成回 TV 对接时**再把 applicationId 与四层接线收口过去。

## 5. 怎么验

- 沙盒无 Android SDK / Gradle 编译链，不能本地 `assemble`；`on: push` 触发 GitHub Actions：`sdkmanager` 现拉 `platforms;android-37.0` + `build-tools;36.0.0` → `gradle :ui:assembleDebug` → 上传 `fongmi-tv-pages-debug`。
- 首次出包就是这条 Compose 编译链的判官，红了按 workflow 的「失败日志 artifact 名带首个错误行」通道定位，只改接线不改方案。
- 真机行为（七条行为规格、D-pad、焦点态等）要等界面方案定了、本地装包实测，CI 全绿不替代。

## 6. 明确不做

不接四层功能工程（`core` / `business` / `deps`）、不接菜妮丝接口与播放链路、不搬旧仓任何源码、不复活 B5 丢弃件与私有协议兼容、不预设任何页面形态素材。功能成果仍在 `shuixiaqingxin/TV` 的 `main`（`6253ad4`，0.0.25 已验回归基线），本仓一次都没碰过它。
