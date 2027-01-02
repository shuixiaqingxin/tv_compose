package dev.fongmi.ui.tv.stage

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 组件层 C 的设计令牌与几何基准。
 *
 * 绝对值按 960×540dp 重定标（tv_557 的 design_width_in_dp / design_height_in_dp 实锤），
 * 不抄 owntv 的 mpx（≈1067×600dp，标尺不同）；只借「按屏宽比例」的思路。
 * 颜色 / 圆角 / 字号 / 间距全部在此收口，页面不写死观感数值。
 */
object StageTokens {
    val Background = Color(0xFF08090B)
    val Panel = Color(0xFF12151A)
    val Surface = Color(0xFF1B1F26)
    val Capsule = Color(0xFF2C323C)
    val OnSurface = Color(0xFFF3F5F9)
    val OnSurfaceDim = Color(0xFF98A2B0)
    /** 菜单未选中项专用：近纯白但略留亮度差，给选中胶囊留层次；不动 OnSurfaceDim 以免连带内容区。 */
    val MenuLabelIdle = Color(0xFFE2E7EF)
    val Accent = Color(0xFF63A9F2)
    val Ring = Color(0xFFE7EDF7)
    val Glow = Color(0x5563A9F2)
    val SweepStart = Color(0x0063A9F2)
    val SweepEnd = Color(0x8863A9F2)

    val CornerPill = 999.dp
    val CornerPanel = 18.dp
    val CornerItem = 12.dp
    val FocusRingWidth = 2.dp
    val ShadowRadius = 12.dp
}

/**
 * 由 BoxWithConstraints 的实测屏宽换算：960 设计像素 = 满屏宽。
 * fx 给 dp，fs 给字号；顶部一行高度、内容起始 y、三件横向占位都从这里取。
 */
@Immutable
data class StageMetrics(val screenWidth: Dp, val screenHeight: Dp) {
    fun fx(px: Float): Dp = screenWidth * (px / DESIGN_WIDTH)
    fun fs(px: Float): TextUnit = (screenWidth.value * (px / DESIGN_WIDTH)).sp

    val topBarHeight: Dp get() = fx(76f)
    val barSideInset: Dp get() = fx(28f)
    val chipWidth: Dp get() = fx(150f)
    val clockSlotWidth: Dp get() = fx(120f)
    val navItemPadding: Dp get() = fx(20f)
    /** 菜单条内部专用间距：与 navGap 拆开，避免调菜单时连带弹层项与内容行。 */
    val menuGap: Dp get() = fx(22f)
    /** 弹层项间距 / 内容行间距：不随菜单观感调整。 */
    val navGap: Dp get() = fx(10f)
    val panelInset: Dp get() = fx(28f)
    val panelTopGap: Dp get() = fx(18f)
    val contentPadding: Dp get() = fx(28f)

    /** 菜单项专用字号：TV 十英尺语言里字略收、靠留白与焦点框撑可读性；中文不一步收到 Netflix 比例。 */
    val menuTitleSize: TextUnit get() = fs(22f)
    /** 时钟 / 弹层标题字号：不与菜单项联动。 */
    val barTitleSize: TextUnit get() = fs(26f)
    val bodySize: TextUnit get() = fs(24f)
    val captionSize: TextUnit get() = fs(19f)

    companion object {
        const val DESIGN_WIDTH = 960f
        const val DESIGN_HEIGHT = 540f
    }
}

val LocalStageMetrics = compositionLocalOf { StageMetrics(960.dp, 540.dp) }
