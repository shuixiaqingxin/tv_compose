package dev.fongmi.ui.tv.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 页面仓自建数据层（页面方案 1 R10 · 口径一「自己做数据，跑可用」）。
 *
 * 纪律：
 * - 只认这里的模型与状态，不复制 02_源码快照/tv_557 的 Java bean，不引 owntv 的
 *   Room 实体 / Paging / Koin / Core 依赖；日后回 shuixiaqingxin/TV 对接时只换实现、不动页面。
 * - 站点切换是全 App 过滤源：分类 / 列表 / 搜索 / 首页行后续各页都读 currentSite。
 * - 空态与加载态由数据层给，不用静态图糊；时钟是纯 UI 时间，不进 Repository 业务模型。
 */
data class Site(val id: String, val name: String)

/** 数据层统一的状态口径；后续各页按状态渲染，不用页面自己猜。 */
enum class LoadState { Loading, Ready, Empty }

/**
 * 播放状态口径：B 完成线要求「依赖真实播放链路的行为在页面仓验到状态口径 + HUD 交互，
 * 真机真播留到 TV 对接阶段」。第一批留好这个接口，播放 HUD 批次接；
 * 当前只由数据层给占位态，不接 core / business / deps，物理隔离不提前解除。
 */
enum class PlaybackPhase { Buffering, PreviewReady, Started }

object AppRepository {

    private val _sites = MutableStateFlow(
        listOf(
            Site("site_a", "站点 A"),
            Site("site_b", "站点 B"),
            Site("site_c", "站点 C"),
        )
    )
    val sites: StateFlow<List<Site>> = _sites.asStateFlow()

    private val _currentSite = MutableStateFlow(_sites.value.first())
    val currentSite: StateFlow<Site> = _currentSite.asStateFlow()

    private val _loadState = MutableStateFlow(LoadState.Ready)
    val loadState: StateFlow<LoadState> = _loadState.asStateFlow()

    private val _playbackPhase = MutableStateFlow(PlaybackPhase.Started)
    val playbackPhase: StateFlow<PlaybackPhase> = _playbackPhase.asStateFlow()

    /** 一次切换让分类 / 列表 / 搜索 / 首页行一起过滤；不触发切页、不动菜单胶囊。 */
    fun switchSite(id: String) {
        val target = _sites.value.firstOrNull { it.id == id } ?: return
        if (target.id == _currentSite.value.id) return
        _loadState.value = LoadState.Loading
        _currentSite.value = target
        _loadState.value = LoadState.Ready
    }

    /** 留给播放 HUD 批次：由数据层驱动「缓冲前隐藏定位预览」这类按状态渲染的行为。 */
    fun setPlaybackPhase(phase: PlaybackPhase) {
        _playbackPhase.value = phase
    }
}
