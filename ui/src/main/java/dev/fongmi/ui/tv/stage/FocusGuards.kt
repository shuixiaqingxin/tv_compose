package dev.fongmi.ui.tv.stage

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.key

/**
 * 长按误触守卫（借 owntv 守卫机制的思路，不搬源码）。
 *
 * 300ms 静默窗口吞掉 OK 自动重复：打开弹层的那次 OK 的 KeyUp 到不了新组件，
 * 所以刻意不等 KeyUp，直接按时间窗口吞。
 */
@Composable
fun rememberOkRepeatGuard(windowMs: Long = 300L): (KeyEvent) -> Boolean {
    val openedAt = remember { SystemClock.elapsedRealtime() }
    return remember(openedAt, windowMs) {
        { ev: KeyEvent ->
            val isOk = ev.key == Key.DirectionCenter || ev.key == Key.Enter
            isOk && SystemClock.elapsedRealtime() - openedAt < windowMs
        }
    }
}

/** 焦点不出界：弹层 / 独立焦点组用它把四个方向的默认出组搜索掐掉。 */
fun Modifier.trapFocusExit(): Modifier = focusProperties {
    left = FocusRequester.Cancel
    right = FocusRequester.Cancel
    up = FocusRequester.Cancel
    down = FocusRequester.Cancel
}
