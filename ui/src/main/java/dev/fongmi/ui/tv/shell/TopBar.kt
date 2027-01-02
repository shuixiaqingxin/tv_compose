package dev.fongmi.ui.tv.shell

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import dev.fongmi.ui.tv.stage.StageClock
import dev.fongmi.ui.tv.stage.StageMetrics
import dev.fongmi.ui.tv.stage.StageNavItem
import dev.fongmi.ui.tv.stage.StageSearchGlyph
import dev.fongmi.ui.tv.stage.StageSitePill

/**
 * 屏幕顶部一行：视觉三件、焦点两区（页面方案 1 R10 §0.1 / §4.6）。
 *
 * - 左上站点 chip：独立焦点组，不进菜单横移序列、不参与切页。
 * - 居中菜单：独立焦点组，搜索图标最左 + 四文字项；当前页深色胶囊、焦点即切页。
 * - 右上时钟：纯展示，不可聚焦。
 * - 组边界用 focusGroup + focusProperties(Cancel) 掐掉默认横移穿过；
 *   ◀ 到 chip 是搜索图标上的专属入口（显式 requestFocus），不走默认焦点搜索。
 */
@Composable
fun TopBar(
    shell: ShellState,
    metrics: StageMetrics,
    currentSiteName: String,
    modifier: Modifier = Modifier,
) {
    val searchInteraction = remember { MutableInteractionSource() }
    val searchRequester = remember { FocusRequester() }
    Row(
        modifier
            .fillMaxWidth()
            .height(metrics.topBarHeight)
            .padding(horizontal = metrics.barSideInset),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StageSitePill(
            siteName = currentSiteName,
            metrics = metrics,
            requester = shell.targets.chip,
            onZone = { shell.focusZone = it },
            onOpen = { shell.openSiteSheet() },
            modifier = Modifier
                .focusGroup()
                .focusProperties {
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                    down = shell.targets.content
                },
        )

        Row(
            Modifier
                .weight(1f)
                .focusGroup()
                .focusProperties {
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                    down = shell.targets.content
                },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StageSearchGlyph(
                metrics = metrics,
                interaction = searchInteraction,
                requester = searchRequester,
                onLeftEdge = {
                    shell.originPage = shell.focusedMenu
                    shell.targets.chip.requestFocus()
                    shell.focusZone = FocusZone.CHIP
                },
            )
            Spacer(Modifier.width(metrics.menuGap))
            Page.entries.forEach { page ->
                StageNavItem(
                    page = page,
                    selected = shell.currentPage == page,
                    metrics = metrics,
                    requester = shell.targets.menu.getValue(page),
                    onMenuFocused = { shell.onMenuFocused(it) },
                )
                if (page != Page.entries.last()) Spacer(Modifier.width(metrics.menuGap))
            }
        }

        StageClock(metrics)
    }
}
