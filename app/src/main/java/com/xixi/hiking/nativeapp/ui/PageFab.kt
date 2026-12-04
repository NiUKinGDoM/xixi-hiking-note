package com.xixi.hiking.nativeapp.ui

import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.xixi.hiking.nativeapp.data.Prefs
import com.xixi.hiking.nativeapp.ui.liquid.liquidGlassSurface
import com.xixi.hiking.nativeapp.ui.theme.LocalIsDark

// ══════════════════════════════════════════════════════════════════
//  ★★2026-12-04 页面级悬浮添加钮 —— 为什么长在这个文件里
//
//  用户要求「计划页 / 记录页的列表视图加一个悬浮添加钮，照待办 app 做」。
//  第一版直接把钮画在页面内部，结果**一进这两页就闪退**。
//
//  原因：页面内容会被 [com.xixi.hiking.nativeapp.ui.liquid.LiquidBackdropHost]
//  整棵录成 `contentBackdrop`（离屏纹理）。钮画在页面里，就成了那棵子树的节点，
//  再拿 contentBackdrop 当采样源 ⇒ 在录制自己的过程中去绘制自己 ⇒
//  GraphicsLayer 递归 ⇒ 首帧直接崩。
//  （底栏 / 顶层弹窗能用 contentBackdrop，是因为它们画在录制子树的**兄弟**位置。）
//
//  让它改采样「纯背景」能不崩，但 52dp 小圆折一层平滑渐变＝什么都看不出来，
//  又回到用户抱怨过的「假玻璃」。所以正解是：**把钮挪到宿主外面**。
//
//  页面只"登记"（我要不要这个钮、点了干什么），真正的按钮由 AppRoot 在
//  LiquidBackdropHost 之后渲染 —— 和底栏同一层，真折射下面的列表内容。
//  这也是本项目既有浮层（顶栏 / 底栏 / 弹窗）的一致做法。
//
//  ★2026-12-04 再改：用户「把添加按钮变为可移动的，我自己移动吧」——
//  位置不再写死 324dp，直接拖。松手写进 Prefs，下次打开还在原地。
// ══════════════════════════════════════════════════════════════════

/**
 * 悬浮添加钮的「登记位」。AppRoot 持有一个实例，页面往里写。
 *
 * 只有 [visible] / [label] 是 state（它们要驱动 AppRoot 重组）；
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

/**
 * 把「有没有钮 / 画在哪 / 弹窗时让位」这一整套挂在 AppRoot 的浮层里。
 *
 * 由 AppRoot 在 [com.xixi.hiking.nativeapp.ui.liquid.LiquidBackdropHost] **之后**调用，
 * 所以它采样 contentBackdrop 是安全的（不在被录制的那棵子树里）。
 */
@Composable
fun BoxScope.PageFabSlot(
    state: PageFabState,
    backdrop: com.kyant.backdrop.Backdrop?
) {
    val context = LocalContext.current
    val cfg = LocalConfiguration.current
    // 边界：左右各留 6dp；上面留 72dp（避开顶栏），下面留 96dp（避开底栏）。
    val maxX = (cfg.screenWidthDp - 52 - 6).toFloat()
    val maxY = (cfg.screenHeightDp - 52 - 96).toFloat()

    // 读档 + 夹到当前屏幕内：换过分辨率 / 改过显示大小，旧坐标可能已在屏幕外。
    var pos by remember(maxX, maxY) {
        val parts = Prefs.getString(context, Prefs.KEY_FAB_POS, "")
            .split(",").mapNotNull { it.trim().toFloatOrNull() }
        mutableStateOf(
            if (parts.size == 2) parts[0].coerceIn(6f, maxX) to parts[1].coerceIn(72f, maxY)
            else null
        )
    }

    // 弹窗打开时不画：弹窗是半透明玻璃，钮在下面会透出一个"加号"影子（实测）。
    if (!state.visible || OverlayOpen.count.intValue > 0) return

    PageFabButton(
        backdrop = backdrop,
        onClick = { state.onClickRef?.invoke() },
        onClickLabel = state.label,
        initialX = pos?.first ?: (maxX - 12f),
        initialY = pos?.second ?: 324f,
        maxX = maxX,
        maxY = maxY,
        onDragEnd = { x, y ->
            pos = x to y
            Prefs.setString(context, Prefs.KEY_FAB_POS, "$x,$y")
        },
        modifier = Modifier.align(Alignment.TopStart)
    )
}

/**
 * 真正的悬浮钮（由 AppRoot 渲染在 LiquidBackdropHost **之后**）。
 *
 * 52dp 真折射液态玻璃圆钮。**可拖动**：按住拖到任意位置，松手保存；
 * 轻点仍然是「新建」。位置用 dp 存，换屏幕密度不会跑偏。
 */
@Composable
fun PageFabButton(
    backdrop: com.kyant.backdrop.Backdrop?,
    onClick: () -> Unit,
    onClickLabel: String,
    initialX: Float,
    initialY: Float,
    maxX: Float,
    maxY: Float,
    minX: Float = 6f,
    minY: Float = 72f,
    onDragEnd: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDark.current
    val density = LocalDensity.current

    // ★用 State 而不是 `var x by`：offset 的 lambda 里读，拖动时只重排不重组。
    val xState = remember(initialX) { mutableFloatStateOf(initialX) }
    val yState = remember(initialY) { mutableFloatStateOf(initialY) }

    Box(
        modifier = modifier
            // ★★2026-12-04 必须用 `offset(x.dp, y.dp)`（组合阶段定坐标），
            //   **不能**用 `offset { IntOffset(...) }`（布局阶段偏移）。
            //   踩过的坑：lambda 版在拖动后，玻璃的绘制位置和布局位置对不上 ——
            //   语义树里钮在右边，像素却画到左下角，而且折射采样错位，
            //   把下方的文字撕成一团彩虹色散。drawBackdrop 是"坐标相关"的元素，
            //   它换位置必须发生在组合阶段，布局阶段的偏移它跟不上。
            .offset(x = xState.floatValue.dp, y = yState.floatValue.dp)
            .zIndex(3f)
            .size(52.dp)
            .liquidGlassSurface(
                // ★折射强度：52dp 的小圆用 6 就够。
                //   12 + depth 会把整块圆做成"鱼眼"，圆里几行文字被拉成彩虹；
                //   6 且不开 depth ⇒ 只有贴着边缘那一圈在弯，中间清透，才像待办 app 的钮。
                backdrop = backdrop, corner = 26, refract = 6f, depth = false,
                frost = if (isDark) 0.08f else 0.06f,
                veilAlpha = if (isDark) 0.30f else 0.24f,
                tint = if (isDark) Color(0xFF8FA6DC) else Color(0xFFDCE6FF),
                tintAlpha = 0.04f, topHighlight = true,
                showShadow = false, edgeWidth = 0.7f
            )
            // ★★2026-12-04 点击 / 拖动用一个**手写**识别器，不用 detectTapGestures +
            //   detectDragGestures 两个叠加：两者都从 DOWN 开始等，实测互相抢事件
            //   （轻点能开新建、但怎么拖都不动）。这里自己判：
            //     · 位移没超过 touchSlop → 抬手时算「点击」
            //     · 超过 → 进入拖动，抬手时保存位置
            //   二者互斥，不会「拖完顺手新建一条」。
            .pointerInput(Unit) {
                val d = density.density
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    // ★★2026-12-04 DOWN 就吃掉，别等判定拖动。
                    //   踩过的坑：不吃 DOWN 的话，事件会继续往下层传 ——
                    //   页面的 verticalScroll 拿到 MOVE 后先消费，本钮的
                    //   `positionChange()` 就恒为 0（它默认忽略已消费事件）：
                    //   于是怎么拖都判不出位移，抬手被当成「点击」，直接弹出新建。
                    //   钮只有 52dp，吃掉这点的滑动不影响列表。
                    down.consume()
                    var dragged = false
                    var finished = false   // true = 正常抬手（不是被系统打断）
                    while (true) {
                        val ev = awaitPointerEvent()
                        // ★不要按 pointer id 过滤：手指数变化时 id 会对不上，
                        //   原来 `?: break` 直接跳出循环，把「松手保存」整段跳过了
                        //   （表现就是：能拖，但位置存不下来）。
                        val ch = ev.changes.firstOrNull() ?: break
                        if (!ch.pressed) {
                            finished = true
                            break
                        }
                        // ★★手算位移，不用 positionChange()：
                        //   它默认「事件已被消费 → 返回 0」。这个钮在浮层最上层，
                        //   祖先谁先 consume 一下，位移就永远读成 0 ——
                        //   表现正是「拖不动、抬手还被当成点击」。
                        val delta = ch.position - ch.previousPosition
                        if (!dragged && delta.getDistance() > viewConfiguration.touchSlop) {
                            dragged = true
                        }
                        if (dragged) {
                            xState.floatValue =
                                (xState.floatValue + delta.x / d).coerceIn(minX, maxX)
                            yState.floatValue =
                                (yState.floatValue + delta.y / d).coerceIn(minY, maxY)
                            ch.consume()
                        }
                    }
                    // 收尾统一处理：拖动就存位置（被打断也存，免得"拖到一半白拖"），
                    // 没拖过且正常抬手才算点击。
                    if (dragged) {
                        onDragEnd(xState.floatValue, yState.floatValue)
                    } else if (finished) {
                        onClick()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Outlined.Add, contentDescription = onClickLabel,
            tint = if (isDark) Color(0xFFC7D2FE) else Color(0xFF4338CA),
            modifier = Modifier.size(26.dp)
        )
    }
}
