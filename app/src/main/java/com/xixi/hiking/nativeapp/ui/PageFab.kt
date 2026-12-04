package com.xixi.hiking.nativeapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// ══════════════════════════════════════════════════════════════════
//  ★★页面级悬浮添加钮的「登记位」（2026-12-04）
//
//  用户要求「计划页 / 记录页的列表视图加一个悬浮添加钮，照待办 app 做」。
//  这里**只负责登记**（这个页面要不要钮、点了干什么）；
//  按钮本体由 [GlassBottomBar] 渲染 —— 位置、材质、玻璃效果全照待办 app：
//  底栏右上角、浮在底栏上方 62dp、52dp 真折射玻璃圆钮。
//
//  ★为什么最初没这么写：第一版直接把钮画在页面内部，拿 contentBackdrop
//    当采样源，结果一进这两页就闪退 —— 钮本身活在被录成 contentBackdrop
//    的子树里，等于「在录制自己的过程中再绘制自己」，GraphicsLayer 递归。
//    （底栏 / 顶层弹窗能用 contentBackdrop，是因为它们画在录制子树的**兄弟**位置。）
//
//  ★2026-12-04 第二版把它挪到宿主外面 + 可拖动。
//    用户否掉：「别可移动了，就放到和待办事项 app 一样的位置上吧」
//    ⇒ 拖动 / 坐标持久化整段删除，位置写死在底栏里，与待办逐像素一致。
// ══════════════════════════════════════════════════════════════════

/**
 * 悬浮添加钮的「登记位」。AppRoot 持有一个实例，页面往里写，底栏读它渲染。
 *
 * 只有 [visible] / [label] 是 state（它们要驱动底栏重组）；
 * [onClickRef] 故意是普通字段 —— lambda 每次重组都是新实例，
 * 写成 state 会「写→重组→再写」死循环。
 */
class PageFabState {
    var visible by mutableStateOf(false)
    var label by mutableStateOf("添加")
    /** 最新点击回调。非 state：读它的时机只在用户按下那一刻。 */
    var onClickRef: (() -> Unit)? = null
    /** 当前登记的页面令牌，用来在切页动画期间只认最后一个 */
    internal var token: Any? = null
}

val LocalPageFab = compositionLocalOf<PageFabState?> { null }

/**
 * 页面调用：声明「我在列表视图，给我一个添加钮」。
 *
 * @param visible 页面自己决定什么时候显示（比如记录页切到「山册」就该收起来）
 * @param label   无障碍朗读，如「添加徒步记录」
 * @param onClick 点击回调（页面自己的 onNew）
 */
@Composable
fun RegisterPageFab(visible: Boolean, label: String, onClick: () -> Unit) {
    val fab = LocalPageFab.current ?: return
    // 每个页面一个稳定令牌：AnimatedContent 过渡时新旧两页会同时组合，
    // 没有令牌的话后组合的那个会把状态改到别的页面的回调上。
    val token = remember { Any() }
    DisposableEffect(fab, token) {
        fab.token = token
        onDispose {
            if (fab.token === token) {
                fab.token = null
                fab.visible = false
                fab.onClickRef = null
            }
        }
    }
    SideEffect {
        if (fab.token === token) {
            fab.visible = visible
            fab.label = label
            fab.onClickRef = onClick
        }
    }
}
