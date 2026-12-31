package dev.fongmi.ui.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.tv.material3.MaterialTheme

/**
 * 页面专用仓的空白起点：只用来让 Compose for TV 编译链跑起来、装上去能开。
 *
 * 新页面方案、界面目标、页结构、导航、主题配色、焦点系统与形态判据尚未确定，
 * 这里一律不预设。唯一带过来的约束是 docs/behavior_tv.md 的七条 TV 交互行为规格
 * （行为带过去，layout / theme / 焦点框 / 配色 token 不带）。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Compose for TV 工程骨架 · 页面方案待定")
                }
            }
        }
    }
}
