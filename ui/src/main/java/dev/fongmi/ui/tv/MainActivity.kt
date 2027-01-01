package dev.fongmi.ui.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.fongmi.ui.tv.shell.TvApp

/**
 * 页面专用仓入口。
 *
 * 第一批（页面方案 1 R10 §5.0 首批）：顶部壳 + 数据层，装配在 shell/TvApp.kt。
 * 锁组、物理隔离、七条行为规格（docs/behavior_tv.md）与本地工作区里的方案文档保持一致；
 * 这里不预设任何后续页结构，各页按 §5.0 分批落。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TvApp() }
    }
}
