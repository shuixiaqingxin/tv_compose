package dev.fongmi.ui.tv.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import kotlinx.coroutines.delay

/** 顶部菜单四文字项（照第一张参照图定死）。 */
enum class Page(val label: String) {
    HOME("首页"), VOD("点播"), LIVE("直播"), SETTINGS("设置");
}

/** 顶部一行是「视觉三件、焦点两区」；弹层与内容各有自己的焦点区，Back 按区分层。 */
enum class FocusZone { CHIP, MENU, SHEET, CONTENT }

@Stable
class FocusTargets {
    val chip = FocusRequester()
    val content = FocusRequester()
    val sheetFirst = FocusRequester()
    val menu: Map<Page, FocusRequester> = Page.entries.associateWith { FocusRequester() }
}

@Stable
class ShellState(val targets: FocusTargets) {

    /** 焦点所在菜单项，立即跟随 D-pad。 */
    var focusedMenu by mutableStateOf(Page.HOME)

    /** 实际显示页，节流后提交：连续 ▶▶▶ 只提交最后一次，不闪屏。 */
    var currentPage by mutableStateOf(Page.HOME)

    var focusZone by mutableStateOf(FocusZone.MENU)
    var siteSheetOpen by mutableStateOf(false)
    var exitArmed by mutableStateOf(false)

    /** 去 chip / 弹层前记住从哪个菜单项出发，回来落回它。 */
    var originPage by mutableStateOf(Page.HOME)

    fun onMenuFocused(page: Page) {
        focusedMenu = page
        focusZone = FocusZone.MENU
    }

    fun openSiteSheet() {
        originPage = focusedMenu
        siteSheetOpen = true
        focusZone = FocusZone.SHEET
    }

    fun closeSiteSheet() {
        siteSheetOpen = false
    }

    /** chip / 弹层收尾：回原菜单项、胶囊不动、不切页。 */
    fun backToOriginMenu() {
        targets.menu[originPage]?.requestFocus()
        focusZone = FocusZone.MENU
    }

    /** ▲ 从内容到顶：落当前页菜单项，不落 chip、不触发额外切页。 */
    fun upToCurrentMenu() {
        targets.menu[currentPage]?.requestFocus()
        focusZone = FocusZone.MENU
    }
}

@Composable
fun rememberShellState(): ShellState {
    val state = remember { ShellState(FocusTargets()) }
    // §4.3 #8 的切页节流：等焦点稳定再换页。
    LaunchedEffect(state.focusedMenu) {
        delay(120)
        state.currentPage = state.focusedMenu
    }
    LaunchedEffect(state.exitArmed) {
        if (state.exitArmed) {
            delay(2000)
            state.exitArmed = false
        }
    }
    return state
}
