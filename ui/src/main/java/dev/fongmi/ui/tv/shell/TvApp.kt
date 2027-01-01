package dev.fongmi.ui.tv.shell

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.tv.material3.MaterialTheme
import dev.fongmi.ui.tv.data.AppRepository
import dev.fongmi.ui.tv.stage.LocalStageMetrics
import dev.fongmi.ui.tv.stage.StageContentAnchor
import dev.fongmi.ui.tv.stage.StageEmphasis
import dev.fongmi.ui.tv.stage.StageMetrics
import dev.fongmi.ui.tv.stage.StagePanel
import dev.fongmi.ui.tv.stage.StageSiteSheet
import dev.fongmi.ui.tv.stage.StageTokens

/**
 * 第一批（页面方案 1 R10 §5.0）：顶部壳 + 数据层。
 *
 * 已落：一行三件 / 焦点两区、▲ 到顶落当前页项、◀ 到 chip 且切完回原菜单项、
 * 焦点即切页（120ms 节流）、分层 Back 骨架、300ms 静默窗口、960×540dp 几何令牌、
 * 组件层 C 的四种自绘焦点态、自建 Repository 与站点全 App 联动回显。
 *
 * 未落（后续批次）：五页内容、播放 HUD、七条行为里依赖真播的状态验到 HUD 交互。
 * 时钟纯展示、不可聚焦；日期与「未配置源」状态胶囊不实现。
 */
@Composable
fun TvApp() {
    val shell = rememberShellState()
    val site by AppRepository.currentSite.collectAsState()
    val loadState by AppRepository.loadState.collectAsState()
    val activity = LocalContext.current as? Activity

    MaterialTheme {
        BoxWithConstraints(Modifier.fillMaxSize().background(StageTokens.Background)) {
            val metrics = StageMetrics(maxWidth, maxHeight)
            CompositionLocalProvider(LocalStageMetrics provides metrics) {
                LaunchedEffect(Unit) {
                    shell.targets.menu.getValue(Page.HOME).requestFocus()
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .onPreviewKeyEvent { ev -> handleBack(ev, shell, activity) },
                ) {
                    Column(Modifier.fillMaxSize()) {
                        TopBar(shell, metrics, site.name)
                        Spacer(Modifier.height(metrics.panelTopGap))
                        StagePanel(
                            metrics,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            Column {
                                Text(
                                    text = "当前页：${shell.currentPage.label}",
                                    color = StageTokens.OnSurface,
                                    fontSize = metrics.bodySize,
                                )
                                Spacer(Modifier.height(metrics.navGap))
                                // 站点切换的全 App 联动回显：后续各页都读同一个 currentSite。
                                Text(
                                    text = "当前站点：${site.name}",
                                    color = StageTokens.OnSurface,
                                    fontSize = metrics.bodySize,
                                )
                                Spacer(Modifier.height(metrics.navGap))
                                Text(
                                    text = "数据层状态：${loadState.name}",
                                    color = StageTokens.OnSurfaceDim,
                                    fontSize = metrics.captionSize,
                                )
                                if (shell.exitArmed) {
                                    Spacer(Modifier.height(metrics.navGap))
                                    Text(
                                        text = "再按一次返回键退出",
                                        color = StageTokens.Accent,
                                        fontSize = metrics.captionSize,
                                    )
                                }
                                Spacer(Modifier.height(metrics.fx(28f)))
                                StageContentAnchor(
                                    metrics = metrics,
                                    requester = shell.targets.content,
                                    onZone = { shell.focusZone = it },
                                    onUp = { shell.upToCurrentMenu() },
                                )
                            }
                        }
                    }

                    if (shell.siteSheetOpen) {
                        StageSiteSheet(
                            metrics = metrics,
                            currentSiteId = site.id,
                            onZone = { shell.focusZone = it },
                            onDismiss = {
                                shell.closeSiteSheet()
                                shell.backToOriginMenu()
                            },
                            onPicked = { id ->
                                AppRepository.switchSite(id)
                                shell.closeSiteSheet()
                                // 切完站点焦点回原菜单项、胶囊不动、不切页。
                                shell.backToOriginMenu()
                            },
                            firstRequester = shell.targets.sheetFirst,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 分层 Back 骨架（后续批次按「播放器 → 弹窗 → 设置 → 搜索回原页 → 顶部退出确认」扩层）。
 * KeyDown 一律吞掉，避免 Activity 默认 Back 直接退出；KeyUp 才执行分层语义。
 */
private fun handleBack(ev: KeyEvent, shell: ShellState, activity: Activity?): Boolean {
    if (ev.key != Key.Back && ev.key != Key.Escape) return false
    if (ev.type != KeyEventType.KeyUp) return true
    return when (shell.focusZone) {
        FocusZone.SHEET -> {
            shell.closeSiteSheet()
            shell.backToOriginMenu()
            true
        }
        FocusZone.CHIP -> {
            shell.backToOriginMenu()
            true
        }
        FocusZone.CONTENT -> {
            shell.upToCurrentMenu()
            true
        }
        FocusZone.MENU -> {
            if (!shell.exitArmed) {
                shell.exitArmed = true
            } else {
                activity?.finish()
            }
            true
        }
    }
}
