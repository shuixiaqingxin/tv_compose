package dev.fongmi.ui.tv.stage

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** 组件层 C 的四种焦点态装饰：借 owntv 的形态语义，自己绘制，不搬 GPLv3 源码。 */
enum class StageEmphasis {
    /** 横向渐变扫光 */
    FX,
    /** 强调填充（选中胶囊用它） */
    FILLED,
    /** 外环 + 抬升（独立焦点组的反馈，菜单项不用它，避免重复高亮） */
    PRIMARY,
    /** 抬升 + 光晕（内容卡片） */
    POSTER,
}

/**
 * 自绘一层皮肤：库给 focusable / clickable / 焦点能力，这里只画观感。
 *
 * R2 ③ 结论：菜单项「聚焦即等于选中胶囊」，胶囊自身轻微 scale/ring 是唯一焦点反馈，
 * 因此 StageNavItem 走 FILLED，不叠加 PRIMARY 外环。
 */
@Composable
fun Modifier.stageSkin(
    emphasis: StageEmphasis,
    focused: Boolean,
    selected: Boolean = false,
    metrics: StageMetrics = LocalStageMetrics.current,
): Modifier {
    val radius = metrics.fx(26f)
    val ring = StageTokens.FocusRingWidth
    return this
        .graphicsLayer {
            val s = if (focused) 1.04f else 1f
            scaleX = s
            scaleY = s
        }
        .drawBehind {
            val cr = CornerRadius(radius.toPx())
            if (focused && emphasis == StageEmphasis.POSTER) {
                drawRoundRect(color = StageTokens.Glow, cornerRadius = cr, alpha = 0.65f)
            }
            val fill = when {
                selected && emphasis == StageEmphasis.FILLED -> StageTokens.Capsule
                emphasis == StageEmphasis.FILLED -> StageTokens.Surface
                emphasis == StageEmphasis.POSTER -> StageTokens.Surface
                else -> StageTokens.Panel
            }
            drawRoundRect(color = fill, cornerRadius = cr)
            if (focused && emphasis == StageEmphasis.FX) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(StageTokens.SweepStart, StageTokens.SweepEnd),
                        startX = 0f,
                        endX = size.width,
                    ),
                    cornerRadius = cr,
                )
            }
            if (focused && (emphasis == StageEmphasis.PRIMARY || emphasis == StageEmphasis.FX)) {
                drawRoundRect(
                    color = StageTokens.Ring,
                    cornerRadius = cr,
                    style = Stroke(width = ring.toPx()),
                )
            }
            if (selected && emphasis == StageEmphasis.FILLED) {
                drawRoundRect(
                    color = StageTokens.Ring.copy(alpha = 0.35f),
                    cornerRadius = cr,
                    style = Stroke(width = (ring / 2).toPx()),
                )
            }
        }
}

/** 轻量版圆角面板底：内容区用它，不做玻璃模糊（要 Android 12+ 与背景图，明确不做）。 */
@Composable
fun Modifier.stagePanelBackground(metrics: StageMetrics = LocalStageMetrics.current): Modifier =
    this.drawBehind {
        drawRoundRect(
            color = StageTokens.Panel,
            cornerRadius = CornerRadius(StageTokens.CornerPanel.toPx()),
        )
    }
