package dev.fongmi.ui.tv.stage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.fongmi.ui.tv.data.AppRepository
import dev.fongmi.ui.tv.data.Site
import dev.fongmi.ui.tv.shell.FocusZone
import dev.fongmi.ui.tv.shell.Page
import kotlinx.coroutines.delay
import java.util.Calendar

/** 遥控器 OK 键：不用 clickable，焦点状态与按键语义都由 focusable + onPreviewKeyEvent 收口。 */
private fun isOkDown(ev: androidx.compose.ui.input.key.KeyEvent): Boolean =
    ev.type == KeyEventType.KeyDown &&
        (ev.key == Key.DirectionCenter || ev.key == Key.Enter)

/** 菜单条最左的独立搜索图标：自绘放大镜，不依赖 material-icons 的具体图标集。 */
@Composable
fun StageSearchGlyph(
    metrics: StageMetrics,
    interaction: MutableInteractionSource,
    requester: FocusRequester,
    onLeftEdge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focused by interaction.collectIsFocusedAsState()
    // 收回第一张参照图语汇：未聚焦时是**无底纯图标**；聚焦时才套 FX 扫光/外环作焦点反馈（焦点态不动）。
    val skin = if (focused) Modifier.stageSkin(StageEmphasis.FX, true, metrics = metrics) else Modifier
    Box(
        modifier
            .size(metrics.fx(58f))
            .focusRequester(requester)
            .onPreviewKeyEvent { ev ->
                // ◀ 专属入口：只在最左项生效，不被内容区吞掉；不与菜单横移序列混用。
                if (ev.type == KeyEventType.KeyDown && ev.key == Key.DirectionLeft) {
                    onLeftEdge(); true
                } else false
            }
            // 鼠标单击落焦点；◀ 到 chip 仍是遥控器专属入口，鼠标改由 chip 自身单击落焦点 + 双击打开。
            .stageTapAdapter(requester = requester)
            .then(skin)
            .focusable(interactionSource = interaction),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(metrics.fx(26f))) {
            val stroke = Stroke(width = (2.dp).toPx())
            val r = size.minDimension * 0.32f
            val c = Offset(size.width * 0.42f, size.height * 0.42f)
            drawCircle(StageTokens.OnSurface, radius = r, center = c, style = stroke)
            drawLine(
                StageTokens.OnSurface,
                start = Offset(c.x + r * 0.75f, c.y + r * 0.75f),
                end = Offset(size.width * 0.88f, size.height * 0.88f),
                strokeWidth = (2.dp).toPx(),
            )
        }
    }
}

/** 左上角独立站点 chip：全 App 站点切换器，不是菜单条成员、不参与「焦点即切页」。 */
@Composable
fun StageSitePill(
    siteName: String,
    metrics: StageMetrics,
    requester: FocusRequester,
    onZone: (FocusZone) -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(
        modifier
            .width(metrics.chipWidth)
            .height(metrics.fx(56f))
            .focusRequester(requester)
            .onFocusChanged { if (it.isFocused) onZone(FocusZone.CHIP) }
            .onPreviewKeyEvent { ev -> if (isOkDown(ev)) { onOpen(); true } else false }
            // R8：chip 获焦不切页；鼠标单击只落焦点，双击才等价于 OK 打开站点弹层。
            .stageTapAdapter(requester = requester, onConfirm = onOpen)
            .stageSkin(StageEmphasis.PRIMARY, focused, metrics = metrics)
            .focusable(interactionSource = interaction),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = siteName,
            color = StageTokens.OnSurface,
            fontSize = metrics.captionSize,
            maxLines = 1,
        )
    }
}

/**
 * 菜单文字项：焦点即切页（获焦回调 onMenuFocused），选中态 = 深色胶囊。
 * R2 ③：聚焦与选中合并成一个视觉件，不另画 PRIMARY 外环/抬升。
 */
@Composable
fun StageNavItem(
    page: Page,
    selected: Boolean,
    metrics: StageMetrics,
    requester: FocusRequester,
    onMenuFocused: (Page) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    // 收回第一张参照图语汇：**未选中且未聚焦的项是纯文字、无圆角底**；
    // 选中仍是深色胶囊 + 细环，focused 非 selected（120ms 切页节流窗口）仍保留原有焦点态，二者都不改。
    val skin = if (selected || focused) {
        Modifier.stageSkin(StageEmphasis.FILLED, focused, selected = selected, metrics = metrics)
    } else {
        Modifier
    }
    Box(
        modifier
            .height(metrics.fx(56f))
            .focusRequester(requester)
            .onFocusChanged { if (it.isFocused) onMenuFocused(page) }
            // 不传 onConfirm：单击立即落焦点，R2 ①「焦点即切页」直接生效，不需要双击。
            .stageTapAdapter(requester = requester)
            .then(skin)
            .focusable(interactionSource = interaction)
            .padding(horizontal = metrics.navItemPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = page.label,
            // 字感三件套：字重加粗一档、未选中近纯白但留一丝亮度差、字距略收紧；字号不动。
            color = if (selected) StageTokens.OnSurface else StageTokens.MenuLabelIdle,
            fontSize = metrics.menuTitleSize,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.3f).sp,
            maxLines = 1,
        )
    }
}

/** 右上时钟：纯展示文字，不可聚焦、不进任何焦点序列、不属业务数据；无日期、无状态胶囊。 */
@Composable
fun StageClock(metrics: StageMetrics, modifier: Modifier = Modifier) {
    var time by remember { mutableStateOf(clockText()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            time = clockText()
        }
    }
    Box(modifier.width(metrics.clockSlotWidth), contentAlignment = Alignment.CenterEnd) {
        Text(text = time, color = StageTokens.OnSurface, fontSize = metrics.barTitleSize)
    }
}

private fun clockText(): String {
    val c = Calendar.getInstance()
    return String.format("%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
}

/** 圆角内容面板骨架：第一批只有占位锚点，后续各页的内容放进 content。 */
@Composable
fun StagePanel(
    metrics: StageMetrics,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .stagePanelBackground(metrics)
            .padding(metrics.contentPadding),
    ) { content() }
}

/** 内容区可聚焦锚点：▲ 到顶落当前页菜单项，第一批用来验纵向焦点路径。 */
@Composable
fun StageContentAnchor(
    metrics: StageMetrics,
    requester: FocusRequester,
    onZone: (FocusZone) -> Unit,
    onUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(
        modifier
            .fillMaxWidth()
            .height(metrics.fx(96f))
            .focusRequester(requester)
            .onFocusChanged { if (it.isFocused) onZone(FocusZone.CONTENT) }
            .onPreviewKeyEvent { ev ->
                // ▲ 从内容到顶：显式落到当前页菜单项，不交给默认焦点搜索。
                if (ev.type == KeyEventType.KeyDown && ev.key == Key.DirectionUp) {
                    onUp(); true
                } else false
            }
            // 单击落焦点进内容区；▲ 到顶回当前页菜单项仍是遥控器路径。
            .stageTapAdapter(requester = requester)
            .stageSkin(StageEmphasis.POSTER, focused, metrics = metrics)
            .focusable(interactionSource = interaction),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "内容区焦点锚点（第一批）",
            color = StageTokens.OnSurfaceDim,
            fontSize = metrics.bodySize,
        )
    }
}

/** 站点选择层：300ms 静默窗口吞 OK 自动重复 + 焦点不出界；切完站点回原菜单项。 */
@Composable
fun StageSiteSheet(
    metrics: StageMetrics,
    currentSiteId: String,
    onZone: (FocusZone) -> Unit,
    onDismiss: () -> Unit,
    onPicked: (String) -> Unit,
    firstRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val guard = rememberOkRepeatGuard()
    val sites by AppRepository.sites.collectAsState()
    LaunchedEffect(Unit) { firstRequester.requestFocus() }
    Box(
        modifier
            .fillMaxSize()
            .background(Color(0xCC05070A))
            .focusGroup()
            .trapFocusExit()
            // 鼠标分区：点遮罩空白处＝Back 分层里的「关弹层」；点弹层项由子控件优先消费，不会误关。
            .stageTapAdapter(onTapExtra = onDismiss)
            .onPreviewKeyEvent { ev ->
                when {
                    guard(ev) -> true
                    ev.type == KeyEventType.KeyDown && ev.key == Key.Back -> {
                        onDismiss(); true
                    }
                    else -> false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .width(metrics.fx(360f))
                .stagePanelBackground(metrics)
                .padding(metrics.contentPadding),
            verticalArrangement = Arrangement.spacedBy(metrics.navGap),
        ) {
            Text("选择站点", color = StageTokens.OnSurface, fontSize = metrics.barTitleSize)
            Spacer(Modifier.height(metrics.fx(8f)))
            sites.forEachIndexed { index, site ->
                StageSheetItem(
                    site = site,
                    selected = site.id == currentSiteId,
                    metrics = metrics,
                    requester = if (index == 0) firstRequester else null,
                    onZone = onZone,
                    onPicked = onPicked,
                )
            }
        }
    }
}

@Composable
private fun StageSheetItem(
    site: Site,
    selected: Boolean,
    metrics: StageMetrics,
    requester: FocusRequester?,
    onZone: (FocusZone) -> Unit,
    onPicked: (String) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val localRequester = remember { FocusRequester() }
    val effective = requester ?: localRequester
    val m = Modifier
        .fillMaxWidth()
        .height(metrics.fx(56f))
        .focusRequester(effective)
        .onFocusChanged { if (it.isFocused) onZone(FocusZone.SHEET) }
        .onPreviewKeyEvent { ev -> if (isOkDown(ev)) { onPicked(site.id); true } else false }
        // 单击落焦点（不选中），双击＝OK 确认选站点，与 300ms 静默窗口的防误触精神一致。
        .stageTapAdapter(requester = effective, onConfirm = { onPicked(site.id) })
        .stageSkin(StageEmphasis.FILLED, focused, selected = selected, metrics = metrics)
        .focusable(interactionSource = interaction)
    Box(m.padding(horizontal = metrics.navItemPadding), contentAlignment = Alignment.CenterStart) {
        Text(text = site.name, color = StageTokens.OnSurface, fontSize = metrics.bodySize)
    }
}
