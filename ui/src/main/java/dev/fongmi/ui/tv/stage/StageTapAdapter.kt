package dev.fongmi.ui.tv.stage

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput

/**
 * 鼠标 / 触摸适配层（B 层）：**单击＝落焦点，双击＝OK 确认**。
 *
 * 来路：fongmi 5.5.7 的 CustomKeyDown* 挂 GestureDetector，
 * onSingleTapConfirmed → onToggle（显隐），onDoubleTap → onKeyCenter / onMenu。
 * 应用宝里鼠标发的是触摸事件，所以旧工程能点、且确认型动作要双击；
 * 第一批只接了 focusable + onPreviewKeyEvent，触摸进去没有消费者，故点不动。
 *
 * Compose 的等价落法：pointerInput + detectTapGestures（不引新依赖、不动锁组）。
 * - 不传 onConfirm 时，detectTapGestures 的 onTap 立即触发：单击落焦点即可，
 *   正好对应 R2 ①「焦点即切页」——菜单项不需要双击。
 * - 传 onConfirm 时，onTap 会等双击判定窗口（等价 onSingleTapConfirmed），
 *   确认型控件（站点 chip、弹层项）才区分单击 / 双击。
 *
 * 分区接收输入：每个可聚焦控件自己挂，弹层遮罩单独挂「单击关闭」；
 * 不全局吞事件，也不改 TV 上的 D-pad / OK / Back 语义。
 */
@Composable
fun Modifier.stageTapAdapter(
    requester: FocusRequester? = null,
    onConfirm: (() -> Unit)? = null,
    onTapExtra: (() -> Unit)? = null,
): Modifier {
    val currentConfirm by rememberUpdatedState(onConfirm)
    val currentExtra by rememberUpdatedState(onTapExtra)
    val currentRequester by rememberUpdatedState(requester)
    return this.pointerInput(onConfirm != null) {
        detectTapGestures(
            onTap = { _: Offset ->
                currentRequester?.requestFocus()
                currentExtra?.invoke()
            },
            onDoubleTap = if (onConfirm != null) {
                { _: Offset -> currentConfirm?.invoke() }
            } else {
                null
            },
        )
    }
}
