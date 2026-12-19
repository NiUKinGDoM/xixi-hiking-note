package com.xixi.hiking.nativeapp.ui

import com.xixi.hiking.nativeapp.ui.theme.C
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.filled.Add
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xixi.hiking.nativeapp.ui.liquid.LocalLiquidBackdrop
import com.xixi.hiking.nativeapp.ui.liquid.LiquidGlass
import com.xixi.hiking.nativeapp.ui.liquid.glassBar
import com.xixi.hiking.nativeapp.ui.liquid.glassPill
import com.xixi.hiking.nativeapp.ui.liquid.liquidGlassChip
import com.xixi.hiking.nativeapp.ui.liquid.liquidGlassSurface
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.xixi.hiking.nativeapp.ui.theme.AccentIndigo
import com.xixi.hiking.nativeapp.ui.theme.NavActiveBlue
import com.xixi.hiking.nativeapp.ui.theme.LocalIsDark
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.xixi.hiking.nativeapp.ui.theme.Ink
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.Speed

/**
 * App 的「外壳」：底部标签栏。
 *
 * ★从 MainActivity 抽出来（2026-11-01）：一是 MainActivity 已经太长，
 *   二是底栏以前是 private，截图测试根本渲染不到它 —— 结果「底栏透明」这个
 *   致命 bug 一直没被发现。现在它是公开组件，测试里能直接铺出来。
 */
/**
 * ★★「再点一次当前 tab」信号（对齐 Web switchTab 里的 `tabId === currentTabId` 分支）
 *
 * Web 的行为：点当前已激活的 tab → **平滑滚回页面顶部** + 刷新该页数据
 * （记录页还会把分页重置回第 1 页）。用户说的"双击底栏回最上层"就是这个。
 *
 * 这里用一个自增计数当信号：底栏 reselect 时 +1，各页面 LaunchedEffect 监听到变化
 * 就把自己的 ScrollState 滚回 0。用计数而不是布尔，是因为「连点两次」也要能各自触发。
 */
object TabReselect {
    val tick = androidx.compose.runtime.mutableIntStateOf(0)
}

enum class AppTab(val label: String, val icon: ImageVector) {
    // ★★2026-11-03 全部换成 **Filled**（用户：「底栏的记录 icon 还是看着小」）
    //
    //   真因不是尺寸 —— 是 Web 用的是 material-icons **字体图标**，那套字形本身就是
    //   filled（实心）。原生之前用 Outlined（只有一圈轮廓），同样 21dp 下：
    //     · 轮廓图形「视觉面积」只有实心的一半 ⇒ 看着小、看着轻
    //     · terrain 尤其明显：它的轮廓线又细又散，跟另外三个实心图标完全不是一个重量
    //   换回 filled 后四个重新等重，记录那颗自然就不显小了。
    OVERVIEW("概览", Icons.Filled.Analytics),
    PLANS("计划", Icons.Filled.EventNote),
    RECORDS("记录", Icons.Filled.Terrain),
    SETTINGS("设置", Icons.Filled.Settings)
}

/**
 * 胶囊形变 —— squash & stretch 的纯计算（单测覆盖）。
 *
 * ★2026-11-06 公式思路来自 Kyant0/AndroidLiquidGlass 的 `LiquidBottomTabs`：
 *     scaleX /= 1 − (v × a).coerceIn(±A)
 *     scaleY *= 1 − (v × b).coerceIn(±B)
 *   `v` 是归一化速度（每秒跨过几整条底栏，见 onDrag 里的除法）。
 *
 * ★量级第五次定版（2026-12-04 对齐待办 app 最新版）：
 *   官方 a=0.75 / A=0.20 → 用户「太夸张，一直在不和谐地跳」
 *   0.025/0.035 → 「太不明显」；0.06/0.08 → 8%；0.09/0.12 → 12%（用户指定）
 *   现在 **按压鼓包从 1.39 收到 1.06**，横向 ±12% 保留。
 *
 *   为什么必须收：胶囊填满整格、贴着底栏内沿（60dp 栏里的 48dp 胶囊），
 *   1.39 会让胶囊鼓出近 20dp，直接压到页面上，看着像多出一层。
 *   1.06 撑到 51dp，上下各留 4dp 呼吸。
 *
 * @param velocity 归一化速度，负值 = 向左
 * @param press    按住进度 0..1；按住时整体放大到 1.06 倍
 * @param bounce   额外缩放系数（1 = 不缩放，保留参数给调用方组合）
 * @return (scaleX, scaleY)
 */
internal fun pillScale(velocity: Float, press: Float, bounce: Float): Pair<Float, Float> {
    // ★★2026-12-07 回到官方 2.0.2 的按压比例：pressedScale = 78/56 = 1.39。
    //   历史：12-04 用户嫌 1.39 鼓得太狠、收到 1.06；12-07 用户又嫌按住"不放大"
    //   （真正的 bug 是 pressProgress 根本不触发，见 pointerDown）。
    //   ★★但 1.39 实测在本工程走不通：胶囊放大 39% 时，内容（图标文字）是另一棵子树、
    //     按格中心布局，框放大而内容不动 ⇒ 内容偏移、底部被 shape 裁；
    //     想给内容也放大（官方 LocalLiquidBottomTabScale）又会触发镜像层重录，
    //     胶囊采到未染色内容（图标变黑块、背景变白）。
    //     这套"镜像层 + 胶囊采样"的架构里，胶囊放大超过 ~15% 必然错位。
    //   ⇒ 折中 1.15：能明显看出按压鼓起，偏移 3.6dp 仍在胶囊内。
    //   ★★几何按用户要求反推：胶囊 48dp、底栏 60dp，要「鼓出底栏上下各 7dp」
    //     ⇒ 目标高 60 + 7*2 = 74dp ⇒ 74/48 = 1.5417。
    //     官方 1.39 在官方尺寸下（56dp 胶囊 / 64dp 栏）正好也是鼓出 ~7dp，两边一致。
    val base = 1f + 0.5417f * press.coerceIn(0f, 1f)
    val stretch = (velocity * 0.09f).coerceIn(-0.12f, 0.12f)
    val squash = (velocity * 0.035f).coerceIn(-0.05f, 0.05f)
    return (base / (1f - stretch) * bounce) to (base * (1f - squash) * bounce)
}

/**
 * 底栏的一格（图标 + 文字）—— **镜像层和可见层共用这一份**。
 *
 * ★为什么必须抽出来共用（2026-12-04 照待办 app 的定版做法）：
 *   胶囊要折射图标，就得靠「镜像层录一份 → combined 采样」。
 *   两层只要内容或尺寸差一点，采样就整体错位
 *   （待办那边历史上表现为"胶囊只折射上半截"）。
 *   共用同一个 composable + 同一条 Modifier 前缀，从根上不可能再错位。
 *
 * @param interactive 可见层传 true（挂点击 + 按压缩放）；镜像层传 false，
 *                    alpha=0 的节点照样收触摸，绝不能挂点击。
 * @param magnify 只在镜像层用：胶囊采样的是这一份，放大后看起来就像
 *                「图标被玻璃放大」。真玻璃不会把正中间的图案撕开，
 *                它给的是整体放大 + 边缘弯折。
 */
@Composable
private fun TabsItems(
    tabWDp: Dp,
    current: AppTab,
    dragPos: Float,
    tintStrength: Float,
    interactive: Boolean,
    hapticView: android.view.View,
    onSelect: (AppTab) -> Unit,
    magnify: Float = 1f,
    /**
     * ★★2026-12-07 按压时内容的放大倍数（官方 LocalLiquidBottomTabScale 的做法）。
     *
     * 为什么必须单独给内容一个缩放：胶囊放大的是**玻璃框**，内容（图标+文字）是
     * 另一棵子树、按格中心布局。框放大 1.39 而内容不动 ⇒ 内容相对框就偏移了，
     * 底部会被 shape 裁掉（用户看到的"字被裁"）。
     * 给内容一个同轴、等比例友好的 1.2 倍，两头都以格中心为轴 ⇒ 内容始终在框里。
     */
    contentScale: Float = 1f
) {
    // ★2026-12-03 换纯亮蓝（原来借 AccentIndigo 是靛紫，用户禁紫且嫌不够亮）
    val accent = NavActiveBlue
    val neutralInk = MaterialTheme.colorScheme.onSurfaceVariant

    AppTab.entries.forEachIndexed { idx, t ->
        val active = t == current

        // ═══════════════════════════════════════════════════════════
        //  ★★2026-12-03 染色（用户：「我要的是染色，胶囊碰到一点就要染一点
        //     蓝色。确认放到哪，哪里就是蓝色」）
        //
        //  按**胶囊边缘接触**算：胶囊覆盖 [pos-0.5, pos+0.5] 格，
        //  按钮占 [idx-0.5, idx+0.5] 格，重叠宽度 = 1 - |pos-idx|。
        //  只要重叠 > 0 就染色，重叠越多越蓝 —— 碰到一点染一点。
        // ═══════════════════════════════════════════════════════════
        val overlap = (1f - kotlin.math.abs(dragPos - idx.toFloat())).coerceIn(0f, 1f)
        // 用 smoothstep 让"刚碰到"也立刻有可见的蓝，而不是淡到看不见
        val eased = overlap * overlap * (3f - 2f * overlap)
        val dragWeight = eased * tintStrength

        // 静止：active 亮蓝、其余中性灰；拖动：全体先褪到灰
        val resting = if (active) accent else neutralInk
        val faded = androidx.compose.ui.graphics.lerp(resting, neutralInk, tintStrength)
        val tinted = androidx.compose.ui.graphics.lerp(faded, accent, dragWeight)
        // 拖动时正在被染到的格也加粗；原 active 褪色后不再加粗
        val labelWeight = if (dragWeight > 0.35f ||
            (active && tintStrength < 0.5f)) FontWeight.Bold else FontWeight.Normal

        // ★2026-11-07 按压反馈：不要"变色块"，要整格像软玻璃被按一下。
        //   非等比缩放（横向 4.5%、纵向 7%）才会"扁"一下；
        //   弹簧 0.38 低于临界阻尼，按下冲过头再收，那一哆嗦就是弹动。
        val tabInteraction = remember { MutableInteractionSource() }
        val pressed by tabInteraction.collectIsPressedAsState()
        val pressProgress by androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (pressed) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.38f, stiffness = 620f),
            label = "navPress$idx"
        )

        // ★灵动感：选中时图标弹一下 + 微微上浮（低阻尼 spring 才有回弹）
        //   放大从 1.18 收到 1.12：图标已经收到 20dp，选中再放到 1.18
        //   等于又胖回 22.4dp，白收小一号。
        val iconScale by androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (active) 1.10f else 1f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = 780f),
            label = "navIconScale$idx"
        )
        val lift by androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (active) -1.5f else 0f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 700f),
            label = "navLift$idx"
        )

        Box(
            modifier = Modifier
                .width(tabWDp)
                .fillMaxHeight()
                .then(
                    if (interactive) {
                        Modifier
                            // 形变加在整格上：graphicsLayer 只影响绘制、不影响命中
                            .graphicsLayer {
                                val p = pressProgress
                                scaleX = 1f - 0.045f * p
                                scaleY = 1f - 0.070f * p
                            }
                            // ★indication = null：底栏不需要涟漪。
                            //   clickable 默认的 ripple 边界是节点矩形，扩散几百毫秒，
                            //   浅色主题下看起来就是"按钮背后一块灰方块"。
                            .clickable(interactionSource = tabInteraction, indication = null) {
                                SafeTap.tap(hapticView)
                                SafeTap.run { onSelect(t) }
                            }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                // 镜像层整体放大：胶囊里的图标文字因此比外面大一号
                modifier = Modifier.graphicsLayer {
                    // ★内容缩放（按压 1.2）与镜像放大（magnify）相乘，都以格中心为轴
                    val sc = magnify * contentScale
                    if (sc != 1f) {
                        scaleX = sc
                        scaleY = sc
                    }
                    // ★★2026-12-04 视觉重心下移 1.2dp。
                    //   布局上这一列是居中的，但"墨迹"偏上：选中图标带 1.10 放大
                    //   + 上浮 1.5dp，往上多探了约 2dp；而 Text 的行高在字下方
                    //   留的空白又多。收小到 19dp/8.5sp 之后这 4dp 的差别肉眼可见
                    //   （图标贴着胶囊顶、文字下方空一大块），这里补回来。
                    translationY = 1.2.dp.toPx()
                }
            ) {
                Icon(
                    imageVector = t.icon,
                    contentDescription = t.label,
                    tint = tinted,
                    modifier = Modifier
                        // ★★2026-12-04 图标 22 → 19dp、文字 10 → 9sp。
                        //   底栏缩到 60dp 后它们若还是原尺寸，48dp 的胶囊里
                        //   上下只剩 1px 空隙，整格像"塞满了"（用户：「图标和文字
                        //   大小，你都没改小啊」）。收小之后内容块 ≈ 34dp，
                        //   胶囊上下各留 7dp 呼吸。
                        .size(19.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                            translationY = lift.dp.toPx()
                        }
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = t.label,
                    fontSize = 9.sp,
                    color = tinted,
                    fontWeight = labelWeight,
                    modifier = Modifier.graphicsLayer {
                        translationY = lift.dp.toPx() * 0.5f
                    }
                )
            }
        }
    }
}

/**
 * 悬浮底部标签栏（液态玻璃 · 按住即可拖动切换）。
 *
 * ★★2026-12-04 整段对齐待办 app 最新版（用户：「参考下待办事项app最新的改动，
 *   学一下，给我改成那样的」）。与上一版的差别就三处，但都是关键：
 *
 *   ① 尺寸仍是本工程原来那套：条高 60dp、内边距 6dp ⇒ 胶囊 48dp、圆角 24
 *      （中途试过官方的 64/4 ⇒ 胶囊 56，用户说"比之前大，看着不协调"，已退回）。
 *   ② 胶囊的采样源补上**底栏玻璃本体**。上一版胶囊只采页面，整块盖在底栏上，
 *      等于在玻璃上凿了个洞：洞里的画面没弯折、没膜、没边光，跟旁边那条
 *      玻璃接不上（待办那边就是用户报的"透过按钮直接透到底栏外面去了"）。
 *   ③ 图标录一份镜像层（alpha=0），放大 1.15 给胶囊采样 ⇒ 胶囊盖在图标**之上**，
 *      里面看到的是被折射+放大的图标文字，而不是"玻璃 + 清晰图标"两层打架。
 *
 * ── 四层结构（顺序不能动）────────────────────────────────────────
 *   ① 玻璃本体    liquidGlassSurface 采样页面，depth 真折射，自己不移动
 *                   exported = barBd（把自己的合成结果导出给胶囊）
 *   ② 图标文字    Row(padding 4dp) —— **可见的那一份**
 *   ③ 镜像层      Row(同一条 fillMaxSize().padding(pad)) + alpha(0) + layerBackdrop
 *                   内容与 ② 完全相同（共用 TabsItems），只录不给看
 *   ④ 选中胶囊    drawBackdrop(combined(页面, 底栏, 镜像), 圆角 24) + lens
 *                   画在最后 = 盖在图标之上
 *
 * ★exported 必须走库的 exported 通道，**不能**在外面套 .layerBackdrop(barBd)：
 *   待办 2026-12-04 实测过，layerBackdrop 套在 drawBackdrop 外面录到的是空图层
 *   （drawBackdrop 自己就有一层离屏，录不进外层 GraphicsLayer），胶囊采样结果
 *   跟不带 barBd 一模一样 —— 就是"挖洞"。
 *
 * ★胶囊盖在图标之上是刻意的：画面里只有一份图标（被折射的那份），
 *   不会出现"清晰图标 + 折射重影"两层打架。
 *
 * ★采样顺序必须是 page → bar → tabs：combined 按序往上叠，
 *   bar 在底栏矩形内是不透明像素（能盖住 page），越界那圈透明（露出 page），
 *   所以胶囊边缘往外多采的那 14dp 不会出现黑边/空边。
 */
@Composable
fun GlassBottomBar(
    current: AppTab,
    backdrop: com.kyant.backdrop.Backdrop?,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    /** 悬浮添加钮是否显示（计划页 / 记录页的列表视图才要） */
    fabVisible: Boolean = false,
    fabLabel: String = "添加",
    onFabClick: (() -> Unit)? = null
) {
    val dark = LocalIsDark.current
    val tabs = AppTab.entries
    val lastIndex = tabs.lastIndex
    // ══════════════════════════════════════════════════════════════
    //  ★★★2026-11-06「能滑到概览，但页面不切」的真根因
    //  pointerInput(tabW) 只在 tabW 变化时重建，它捕获的 current 是首次组合的值。
    //  ⇒ 用 rememberUpdatedState 拿"最新的 current"，lambda 每次读都取当前值，
    //     而 pointerInput 不会被重启（重启会打断进行中的拖动）。
    // ══════════════════════════════════════════════════════════════
    val liveCurrent by rememberUpdatedState(current)
    val hapticView = androidx.compose.ui.platform.LocalView.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // 指示块位置：浮点索引，可以停在 1.4 这种"两格之间"的位置（拖动跟手）
    val indicator = remember { Animatable(tabs.indexOf(current).toFloat()) }
    // 面板惯性位移（对标官方 offsetAnimation）：拖动时整条底栏跟手滑 ≤4dp
    val panelShift = remember { Animatable(0f) }
    var dragging by remember { mutableStateOf(false) }
    var dragPos by remember { mutableFloatStateOf(0f) }

    val tintStrength by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (dragging) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 320f),
        label = "navDragTint"
    )

    // ══════════════════════════════════════════════════════════════
    //  ★★★2026-11-06「拖到概览松手，又自己跳回去」的根因
    //  松手时 onDragEnd 是**先**写 dragging = false、**再**调 onSelect 改 current：
    //  effect 若以 (current, dragging) 为 key，会在 current 还是旧值时重启，
    //  把胶囊硬拽回旧格，还顺手取消掉"滑向新格"的动画。
    //  ⇒ key 只留 current；drag 松手不自己播动画（没切页时才自己弹回）。
    // ══════════════════════════════════════════════════════════════
    LaunchedEffect(current) {
        if (!dragging) {
            indicator.animateTo(
                tabs.indexOf(current).toFloat(),
                spring(dampingRatio = 0.62f, stiffness = 420f)
            )
        }
    }

    // ★★2026-12-04 尺寸回到本工程原来那套：条高 60dp、pad 6dp ⇒ 胶囊 48dp（圆角 24）。
    //   上一版照官方 LiquidBottomTabs 用了 64/4（胶囊 56），条高压了页面一截、
    //   胶囊也胖了一圈，用户：「底栏比之前大，看着不协调，改回之前大小尺寸」。
    //   ⇒ 尺寸/内距/圆角回到 60/6/24，**材质参数一律不动**（膜 0 / 位移自动 / 色散开）。
    val barHeight = 60.dp
    val pad = 6.dp

    // ★胶囊的三层采样源（见上方长注释）
    val tabsBd = rememberLayerBackdrop()
    val barBd = rememberLayerBackdrop()
    val pageBd = backdrop ?: remember { emptyBackdrop() }
    val pillBd = rememberCombinedBackdrop(pageBd, barBd, tabsBd)

    // ══════════════════════════════════════════════════════════════
    //  ★★悬浮钮必须**占住自己那块高度**，不能靠负 offset 飘出去
    //
    //  待办的写法是 `align(TopEnd) + offset(y = -62.dp)`，视觉上完全一样，
    //  但在 Compose 里超出父边界的子节点**画得出来、点不到**：
    //  命中测试会按父节点的 bounds 先裁一遍，手指落在父框外面的事件根本
    //  不会下发给子节点。实测就是"按钮在那儿，怎么点都没反应"。
    //
    //  所以这里让外层容器高度 = 底栏 + 悬浮钮预留位（62dp = 52 钮 + 10 间隙），
    //  钮贴在容器顶部、底栏贴底 —— 视觉位置与待办逐像素一致，但全程在父框内。
    //  外层容器本身不挂点击，中间那 10dp 空隙不会吃掉页面的手势。
    // ══════════════════════════════════════════════════════════════
    val fabSlot = if (fabVisible && onFabClick != null) 62.dp else 0.dp

    Box(modifier = modifier.fillMaxWidth().height(barHeight + fabSlot)) {
        //  悬浮添加钮 —— 位置与待办 app 完全一致：
        //  底栏右上角内侧对齐，整体浮在底栏**上方**（钮 52 + 间隙 10）。
        //  ★2026-12-04 用户否掉可拖动方案：「就放到和待办事项 app 一样的位置上吧」
        //  ⇒ 这里写死，不再存坐标、不再有拖动手势。
        //  弹窗打开时不画：弹窗是半透明玻璃，钮在下面会透出一个"加号"影子。
        // ═══════════════════════════════════════════════════════════
        if (fabVisible && onFabClick != null && OverlayOpen.count.intValue == 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .zIndex(2f)
                    .size(52.dp)
                    .liquidGlassSurface(
                        backdrop = backdrop, corner = 26, refract = 12f, depth = true,
                        frost = if (dark) 0.08f else 0.06f,
                        veilAlpha = if (dark) 0.30f else 0.24f,
                        tint = if (dark) Color(0xFF8FA6DC) else Color(0xFFDCE6FF),
                        tintAlpha = 0.04f, topHighlight = true,
                        showShadow = false, edgeWidth = 0.4f
                    )
                    .safeClickable(onClickLabel = fabLabel, onClick = onFabClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Add, contentDescription = fabLabel,
                    tint = if (dark) Color(0xFFC7D2FE) else C.indigo700,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // ★★三个**兄弟**节点，绝对不能嵌套（2026-11-02 方块第五次修复）：
        //   库里 DrawBackdropNode 是 shouldAutoInvalidate = false，
        //   离屏图不会因子节点移动自动失效 ⇒ 指示块若嵌在底栏离屏层里，
        //   旧位置会留一块残影。现在底栏自己不动、胶囊/图标都是平级节点。
        BoxWithConstraints(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(barHeight)) {
            // ★尺寸保护：极端情况下会给出 Infinity 约束，直接 toPx() 会抛
            //   IllegalArgumentException，抛在测量阶段就是整个 App 闪退。
            val safeW = if (maxWidth.value.isFinite()) maxWidth else 0.dp
            val tabWDp = ((safeW - pad * 2) / tabs.size).coerceAtLeast(0.dp)
            val tabW = with(density) { tabWDp.toPx() }.coerceAtLeast(1f)
            val padPx = with(density) { pad.toPx() }
            // ★胶囊占满一格（tabWDp）：起点已含 padPx，再减 pad 会整体偏左 4dp
            val pillWDp = tabWDp
            val pillHDp = (barHeight - pad * 2).coerceAtLeast(0.dp)

            // 面板位移：按屏幕宽度归一化后取 EaseOut，封顶 4dp
            val maxPanelShift = 4.dp.value * density.density
            val panelFraction = if (safeW.value > 0f)
                (panelShift.value / (safeW.value * density.density)).coerceIn(-1f, 1f) else 0f
            val panelOffset = maxPanelShift * kotlin.math.sign(panelFraction) *
                androidx.compose.animation.core.EaseOut.transform(kotlin.math.abs(panelFraction))

            // ① 玻璃本体（唯一离屏层；它自己不动，所以不会留残影）
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationX = panelOffset }
                    .liquidGlassSurface(
                        backdrop = backdrop,
                        corner = 26,
                        // depth 开启：AGSL 的体积折射分支，不是只弯边缘，
                        // 而是按厚度做体积弯折 —— 中间区域也会跟着折射。
                        refract = 22f,
                        // ★★2026-12-04 位移显式收到 14dp（自动公式是 band×1.1 ≈ 35dp）：
                        //   35dp 相当于把采样点拽到底栏外 35dp，正好把下方日历格子
                        //   整块捞进玻璃中部 ⇒ 底栏里横着一条灰扑扑的脏带（截图确认）。
                        //   待办那边同样参数不显脏，是因为它的页面是纯白列表卡片；
                        //   徒步概览页底部是彩色日历格，弯折进来就成了灰带。
                        //   收到 8dp 才真正只弯边缘：14dp 时底部仍把页面文字
                        //   （"总记录数 1次 / 累计徒步 1680m"）拽进玻璃下沿，糊成重影。
                        // ★★2026-12-04 位移回到自动公式（band × 1.1 ≈ 35dp）。
                        //   上一版为了压住日历透上来，把它收到 8dp + 加 0.30 白膜 + 关色散，
                        //   三刀下去「液态」直接没了（用户：「底栏的 liquid 效果怎么没有了？
                        //   添加按钮的还在啊」）—— 钮和底栏的差别就差在这三个参数上。
                        //   铁律（见 LiquidGlass.kt 开头）：不许用降低玻璃效果来换别的东西。
                        refractAmount = -1f,
                        depth = true,
                        // ★模糊只留"毛感"：0.6dp。与待办底栏逐参数一致，
                        //   糊重了折射的弯折细节就被抹平，看着像磨砂塑料。
                        frost = if (dark) 0.08f else 0.06f,
                        // ★★2026-12-04 白膜归零（与待办一致）。
                        //   上一版 0.30/0.36 是为了让日历格「透不上来」——方向反了：
                        //   液态玻璃的存在感来自**透过它看到的内容被弯折**，
                        //   刷一层 30% 白膜等于把玻璃变成一块磨砂亚克力。
                        //   内容脏不脏交给折射本身去表达，不加膜。
                        veilAlpha = 0f,
                        tint = if (dark) Color(0xFF9FB4E8) else Color(0xFFDCE6FF),
                        tintAlpha = 0.015f,
                        showShadow = false,
                        edgeWidth = 0.42f,
                        // ★色散打开（走库默认）：这是液态玻璃的招牌，
                        //   也让底栏和悬浮钮/待办保持同一套材质语言。
                        chromatic = true,
                        // ★把"玻璃画完的整块结果"导出给胶囊采样（见长注释）
                        exported = barBd
                    )
            )

            // ★★2026-12-07 真正的「按下」状态 —— 用户报「长按胶囊不放大了」。
            //   根因：pressProgress 原来只认 dragging，而 dragging 由 detectDragGestures 的
            //   onDragStart 触发，**必须超过 touch slop**（手指移动几个像素）才算。
            //   于是"按住不动"永远 pressProgress=0，胶囊当然不鼓。
            //   官方 2.0.2 的 DampedDragAnimation 把 press 和 drag 分成两套状态，
            //   这里补一个独立的 pointerDown：按下即 true，抬起/取消即 false。
            var pointerDown by remember { mutableStateOf(false) }

            // 按住进度（连续值）：胶囊据此平滑鼓起。按下 或 拖动都算
            val pressProgress by androidx.compose.animation.core.animateFloatAsState(
                targetValue = if (dragging || pointerDown) 1f else 0f,
                animationSpec = spring(dampingRatio = 0.60f, stiffness = 250f),
                label = "pillPress"
            )

            // 形变速度（归一化到「每秒跨过几格」）
            val shapeVel = remember { Animatable(0f) }
            // 手算平滑值必须 remember，否则每次重组归零（拖到一半重组就抖一下）
            var smoothedVel by remember { mutableFloatStateOf(0f) }
            val velTracker = remember { androidx.compose.ui.input.pointer.util.VelocityTracker() }

            // ② 图标文字（可见的那一份）—— 必须先画，胶囊（④）盖在它上面
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad)
                    // ★★独立的按下检测：只负责"手指在不在"，不消费任何事件，
                    //   所以和下面的 detectDragGestures、以及各格的 clickable 完全不打架。
                    //   ★用最底层的 awaitPointerEvent（Initial 阶段）读 pressed，
                    //     不依赖 awaitEachGesture / detectTapGestures —— 那些会和拖动抢手势。
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val e = awaitPointerEvent(
                                    androidx.compose.ui.input.pointer.PointerEventPass.Initial
                                )
                                pointerDown = e.changes.any { it.pressed }
                            }
                        }
                    }
                    .pointerInput(tabW) {
                        // 按下后超过 touch slop 就接管，不再等 500ms 长按。
                        // 手没移动时 onDragStart 不会触发，clickable 照常收点击。
                        detectDragGestures(
                            onDragStart = {
                                try {
                                    if (com.xixi.hiking.nativeapp.data.UiPrefs.haptic) {
                                        hapticView.performHapticFeedback(
                                            android.view.HapticFeedbackConstants.CLOCK_TICK
                                        )
                                    }
                                } catch (t: Throwable) {
                                }
                                dragPos = indicator.value
                                velTracker.resetTracking()
                                smoothedVel = 0f
                                scope.launch { shapeVel.snapTo(0f) }
                                dragging = true
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                dragPos = (dragPos + amount.x / tabW)
                                    .coerceIn(0f, lastIndex.toFloat())
                                scope.launch { indicator.snapTo(dragPos) }

                                // 速度：VelocityTracker 线性回归 + 指数平滑，
                                // 然后**直接 snap**，绝不进 spring ——
                                // 让 spring 去追高频速度会每帧重新瞄准，胶囊原地抽搐。
                                try {
                                    velTracker.addPosition(
                                        change.uptimeMillis,
                                        Offset(dragPos, 0f)
                                    )
                                    val raw = velTracker.calculateVelocity().x /
                                        lastIndex.coerceAtLeast(1).toFloat()
                                    smoothedVel += (raw - smoothedVel) * 0.30f
                                } catch (t: Throwable) {
                                    smoothedVel = 0f
                                }
                                scope.launch { shapeVel.snapTo(smoothedVel) }

                                // 整条底栏跟手挪一点（最多 4dp），"被拽了一下"的实感
                                scope.launch { panelShift.snapTo(panelShift.value + amount.x) }
                            },
                            onDragEnd = {
                                dragging = false
                                val idx = dragPos.roundToInt().coerceIn(0, lastIndex)
                                val target = tabs.getOrNull(idx)
                                if (target != null && target != liveCurrent) {
                                    // 切页了：不要在这里 animateTo（会和上面的
                                    // LaunchedEffect 抢同一个 Animatable，谁后启动谁赢）
                                    onSelect(target)
                                } else {
                                    scope.launch {
                                        indicator.animateTo(
                                            idx.toFloat(),
                                            spring(dampingRatio = 0.62f, stiffness = 420f)
                                        )
                                    }
                                }
                                // 形变/位移收回：临界阻尼直接躺平，绝不过冲
                                scope.launch {
                                    shapeVel.animateTo(
                                        0f,
                                        spring(dampingRatio = 1f, stiffness = 240f,
                                            visibilityThreshold = 0.001f)
                                    )
                                }
                                scope.launch {
                                    panelShift.animateTo(
                                        0f,
                                        spring(dampingRatio = 1f, stiffness = 300f,
                                            visibilityThreshold = 0.5f)
                                    )
                                }
                            },
                            onDragCancel = {
                                dragging = false
                                scope.launch {
                                    indicator.animateTo(
                                        tabs.indexOf(liveCurrent).toFloat(),
                                        spring(dampingRatio = 0.8f, stiffness = 400f)
                                    )
                                }
                                scope.launch {
                                    shapeVel.animateTo(
                                        0f,
                                        spring(dampingRatio = 1f, stiffness = 240f,
                                            visibilityThreshold = 0.001f)
                                    )
                                }
                                scope.launch {
                                    panelShift.animateTo(
                                        0f,
                                        spring(dampingRatio = 1f, stiffness = 300f,
                                            visibilityThreshold = 0.5f)
                                    )
                                }
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                TabsItems(
                    tabWDp = tabWDp, current = current,
                    dragPos = dragPos, tintStrength = tintStrength,
                    interactive = true, hapticView = hapticView, onSelect = onSelect
                )
            }

            // ③ 镜像层：录一份完全相同的图标给胶囊采样（alpha=0，画了看不见）
            //   ★Modifier 前缀必须与 ② 一模一样（fillMaxSize().padding(pad)）：
            //     差 1dp，采样就整体错位 —— 这正是"只折射上半截"的根因。
            //   ★alpha(0f) 必须在 layerBackdrop 之前（外层），否则录进去的也是透明的。
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .alpha(0f)
                    // ★镜像层是给胶囊采样的**纯视觉副本**，必须对无障碍隐藏：
                    //   否则读屏会把 4 个标签读两遍，语义树里也会出现两个同名节点
                    //   （测试里 onNode(hasText("记录")) 直接报"找到 2 个"）。
                    .clearAndSetSemantics { }
                    .layerBackdrop(tabsBd)
            ) {
                TabsItems(
                    tabWDp = tabWDp, current = current,
                    dragPos = dragPos, tintStrength = tintStrength,
                    interactive = false, hapticView = hapticView, onSelect = onSelect,
                    // 放大 15%：胶囊采样这一份 ⇒ 胶囊里的图标文字比外面大一号，
                    // 看上去就是"被玻璃放大了一档"，而不是"贴在玻璃上"。
                    // ★★2026-12-07 固定 1.0（原来 1.15）：
                    //   1.15 × 胶囊 1.39 = 1.6 倍，图标文字撑出胶囊被 shape 裁掉。
                    //   ★不能改成"按下时动态变 1.0"——magnify 一变镜像层就重录，
                    //     胶囊会采样到空/错内容（实测按下时图标直接变黑块）。
                    //   现在"被玻璃放大"的观感由胶囊本体的 1.39 负责，不再靠镜像预放大。
                    magnify = 1.15f
                )
            }

            // ④ 选中胶囊 —— 盖在图标之上，采样「页面 + 底栏玻璃 + 镜像图标」
            //   所以胶囊里看到的就是被折射的图标和文字。
            //   跟手滑 + 速度形变 + 按压鼓起都只改自己的 graphicsLayer（链结构不变，无残影）。
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            // BoxWithConstraints 本身无 padding，胶囊 offset 要自己带 padPx
                            (indicator.value * tabW + padPx).roundToInt(),
                            padPx.roundToInt()
                        )
                    }
                    .width(pillWDp)
                    .height(pillHDp)
                    .liquidGlassSurface(
                        // ★采样 combined：页面 + 底栏 + 镜像图标 ⇒ 胶囊内部是真·折射后的图标文字
                        backdrop = pillBd,
                        // ★用户 2026-12-07：「去掉底栏磨砂」——胶囊不叠颗粒
                        grain = false,
                        // 胶囊圆角 = 高度的一半（48 / 2 = 24）⇒ 真胶囊，不是圆角矩形
                        corner = 24,
                        // ★★2026-12-07 缩放移进库的 layerBlock（官方 2.0.2 做法）：
                        //   外层 graphicsLayer 只放大玻璃外壳，采样坐标不跟 → 图标文字被裁一半。
                        //   layerBlock 是库自己的绘制层，玻璃**连同采样内容**一起缩放，坐标一致。
                        //   ★必须恒定传（不能按压时传 null），否则链长度变化会留离屏残影。
                        layerBlock = {
                            val sc = pillScale(shapeVel.value, pressProgress, 1f)
                            scaleX = sc.first
                            scaleY = sc.second
                        },
                        // ★「狠」不靠带宽，靠放大：
                        //   · 带宽只决定"多大面积参与弯折"，22dp 已覆盖胶囊大半圈，
                        //     中间只剩平面 —— 这旋钮到顶了，对观感几乎没贡献。
                        //   · 位移决定"弯多狠"，可它带方向性：5dp 就把正圆环拉成竖椭圆，
                        //     像图标被拉坏。所以位移守在 3.5dp（官方 lens 的 0.71 比例）。
                        //   · 真正的狠劲来自镜像层 magnify 1.15：等比放大，圆还是圆。
                        // ★色散必须关：11sp 的字被 3dp 色散镶一圈彩边，像压坏的印刷品。
                        // ★frost 必须是 0：胶囊采样的是镜像图标 + 文字，任何模糊都在糊字。
                        refract = 14f,
                        refractAmount = 3.5f,
                        chromatic = false,
                        depth = false,
                        frost = 0f,
                        // 白膜不能太厚：图标现在在胶囊**里面**，膜越厚字越淡
                        veilAlpha = 0.10f,
                        tint = if (dark) Color(0xFF8FA6DC) else Color(0xFFE3EBFF),
                        tintAlpha = 0.05f,
                        topHighlight = true,
                        showShadow = false,
                        edgeWidth = 0.42f
                    )
            )
        }
    }
}

// ══════════════════════════════════════════════════════════════════
//  顶栏 —— 真模糊 + 羽化过渡（2026-11-02 重做）
//
//  用户原话：「顶栏的模糊过渡依然很丑……别切两条横条一弄就完事」。
//
//  ★为什么之前丑
//    上一版是在内容区顶上盖一条 12dp 的「背景色 → 透明」渐变。那是**盖色块**，
//    不是过渡：色块有边、有厚度，底下没有东西被糊掉，看起来就是贴了两条横杠。
//
//  ★别的软件（iOS 导航栏 / 安卓大型标题栏 / Spotify、Telegram）怎么做的
//    ① 顶栏是一层**真材质**：采样底下滚动的内容，做高斯模糊（不是半透明白）；
//    ② 这层材质的下沿**用 alpha 蒙版羽化**——模糊强度从"全"渐隐到"无"，
//       而不是模糊突然截断；
//    ③ 颜色只是很薄的一层 tint，主要靠模糊把内容"化掉"。
//    所以这里也这么做：drawBackdrop 真糊 + DstIn 渐变蒙版收口。
//
//  ★内容必须能从玻璃底下划过 —— 所以各页面顶部留 TopBarHeight 的内边距，
//    而不是把页面整体往下推（推下去就永远没有东西经过玻璃，模糊等于没做）。
// ══════════════════════════════════════════════════════════════════


private val TopBarRowHeight = 42.dp

/** 羽化带高度：模糊/膜在这个区间里渐变到零。短了像切一刀，长了会把正文糊掉 */
private val TopBarFeather = 14.dp

/**
 * 顶栏占用的总高度（实体 + 羽化）。
 *
 * ★页面拿它当顶部留白 —— 必须包含**羽化带**：
 *   只让开实体部分的话，第一行内容正好落在羽化带里，会被膜色洗白（截图里就是那种"发灰的一条"）。
 *   让开整条之后：静止时内容完全在玻璃外，一滚动才慢慢化进玻璃里。
 */
val TopBarHeight = TopBarRowHeight + TopBarFeather

/** 羽化曲线：smoothstep（1 − 3t² + 2t³）。比线性柔和得多，肉眼看不出"分段" */
private fun featherAlpha(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return 1f - (x * x * (3f - 2f * x))
}

/**
 * 生成"上实下虚"的竖向 alpha 蒙版。
 *
 * @param solidFraction 固实段占比（= 顶栏高度 / 总高度）
 * @param color         蒙版颜色。做 alpha 遮罩时传白色 + [BlendMode.DstIn]；
 *                      做膜色时传背景色，alpha 会乘 [peak]。
 * @param peak          峰值不透明度（膜色用，遮罩传 1f）
 */
private fun featherBrush(solidFraction: Float, color: Color, peak: Float = 1f): Brush {
    val f = solidFraction.coerceIn(0f, 0.98f)
    val span = 1f - f
    val stops = listOf(0f, 0.20f, 0.42f, 0.62f, 0.80f, 0.92f)
    val list = ArrayList<Pair<Float, Color>>(stops.size + 2)
    list += 0f to color.copy(alpha = color.alpha * peak)
    list += f to color.copy(alpha = color.alpha * peak)
    stops.forEach { t ->
        list += (f + span * t) to color.copy(alpha = color.alpha * peak * featherAlpha(t))
    }
    list += 1f to color.copy(alpha = 0f)
    return Brush.verticalGradient(colorStops = list.toTypedArray())
}

/**
 * 顶栏（浮层 · 真模糊 · 羽化收口）。
 *
 * 必须画在 [com.xixi.hiking.nativeapp.ui.liquid.LiquidBackdropHost] **之外**
 * （和底栏一样），否则采样的就是自己录的那一层 = 自折射。
 *
 * @param backdrop 整页内容的 backdrop（滚到玻璃底下的东西就是模糊它的）
 * @param title    标题（点击改名，与 Web 版一致）
 */
@Composable
fun TopGlassBar(
    title: String,
    onEditTitle: () -> Unit,
    backdrop: com.kyant.backdrop.Backdrop,
    modifier: Modifier = Modifier,
    /** 右侧插槽：帧率胶囊（Web 版 fpsDisplay 就在标题行右边） */
    trailing: (@Composable () -> Unit)? = null
) {
    val dark = LocalIsDark.current
    // ★玻璃一直铺到屏幕**最顶**（含状态栏），不在状态栏下沿留一道接缝：
    //   那样会出现"状态栏一块、顶栏一块"的两段感，正是用户嫌弃的东西。
    //   状态栏高度在这里自己算，标题行往下让，其余照旧。
    val density = LocalDensity.current
    val statusTop = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val solidPart = statusTop + TopBarRowHeight
    val total = solidPart + TopBarFeather
    val solidFraction = solidPart / total

    // 膜色必须和 App 背景最上面那一条**完全一致**，否则顶栏上沿和状态栏之间会留一道缝。
    // （与 MainActivity.drawAppBackground 的起始色相同）
    val bgTop = if (dark) Color(0xFF0B1120) else Color(0xFFF7F8FD)

    // 模糊半径：顶栏要"糊成一片色"，太小等于没糊（8dp 还能看出字影）
    val effects: BackdropEffectScope.() -> Unit = remember {
        {
            // ★★2026-12-07 回滚：试过写 AGSL 做"变半径渐进模糊"，用户一眼看出毛病 ——
            //   「把下边的文字散开了」。原因是 9 点采样在大半径下等于把文字叠出 8 个副本，
            //   看到的是**重影**，不是模糊。真高斯要几十个采样点，顶栏全宽撑不住。
            //   ⇒ 回到库自带的 blur：均匀模糊 + 羽化蒙版，这就是"就模糊"该有的样子。
            // 真机上个别驱动创建 RenderEffect 会抛 —— 抛在 draw 阶段就是闪退，必须兜住
            try {
                blur(radius = 22.dp.toPx())
            } catch (t: Throwable) {
                // 没有模糊就只剩膜色，视觉降级但绝不崩
            }
        }
    }
    val shapeProvider: () -> Shape = remember { { RectangleShape } }

    Box(modifier = modifier.fillMaxWidth().height(total)) {
        if (LiquidGlass.gpuEffectsUsable) {
            // ① 真模糊层 —— 采样页面内容，再用羽化蒙版把下沿"化开"
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        // DstIn：只保留蒙版里有 alpha 的像素 ⇒ 下沿自然渐隐
                        drawRect(
                            brush = featherBrush(solidFraction, Color.White),
                            blendMode = BlendMode.DstIn
                        )
                    }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = shapeProvider,
                        effects = effects,
                        highlight = null,
                        shadow = null,
                        innerShadow = null,
                        layerBlock = null
                    )
            )
        }
        // ② 膜色（同一根羽化曲线）
        //
        // ★★★2026-11-07 用户：「顶栏的白色模糊，能不能弄成透明的？
        //   现在顶栏有一坨白色，模糊是模糊的，能不能再美观一点？」
        //
        //   上一版 peak 是 0.62（深色 0.72）—— 62% 的白膜铺在 22dp 模糊层上，
        //   等于在模糊外面又刷了一层白漆，屏幕上就是一条实心白条，
        //   模糊的效果全被盖住了，"玻"是有了，"璃"没了。
        //
        //   ⇒ 膜降到 0.26（深色 0.34）。这层膜的唯一职责是**把滚过去的字压住**，
        //    让它不跟标题打架；真正把内容"化开"的是下面那层 22dp 模糊。
        //    降到 0.26 之后：模糊能看出来了（背后有内容的明暗起伏），
        //    顶栏不再是白块，而是一层薄雾。
        //   ★不能再低了（试过 0.16）：快速滚动时文字轮廓会透出来，
        //    标题行会显得脏 —— 0.26 是"能看见模糊、又不透字"的分界。
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = featherBrush(
                            solidFraction, bgTop,
                            peak = if (dark) 0.34f else 0.26f
                        )
                    )
                }
        )
        // ③ 标题（永远清晰，不参与羽化）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = statusTop)
                .height(TopBarRowHeight)
                .padding(start = 18.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🏔️", fontSize = 18.sp)
            Spacer(Modifier.width(6.dp))
            // ★★2026-11-03 修「帧率胶囊把标题挡住」：
            //   上一版标题用 weight(1f, fill=false) + 一个 weight(1f) 的 Spacer，
            //   两个权重按剩余空间**按比例**分 —— 标题先量、余量不够时就把文字画到
            //   胶囊底下去（Compose 里 Text 不受 sibling 挤压，只会被 weight 分配的空间裁）。
            //   现在标题自己吃掉**剩余的全部宽度**（weight(1f) + Ellipsis），
            //   胶囊在 Row 末尾按自身宽度占位，两者永远不可能重叠。
            Text(
                title.ifBlank { "徒步小记" },
                // ★2026-11-03 第三次调（用户：「顶栏标题和下面的内容有点太宽了，隔得有点远」）
                //   22sp 是 Web 的 #appTitle 值，但那是给「浏览器里一条细标题栏」用的；
                //   原生的顶栏下面是面板标题（17.5sp），两者差 4.5sp + 一条羽化带，
                //   视觉上就是"上面一个大字、隔老远才见内容"。
                //   现在 20sp、行高 46、羽化 22 —— 顶栏总高从 76dp 收到 68dp。
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                    .safeClickable(onClick = onEditTitle)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

/**
 * ★顶栏帧率胶囊（1:1 对齐 Web 版 .fps-display）
 *
 * Web：橙色 rgba(251,146,60,0.35) 底 + 白字 + 等宽字体 + 999 圆角 + 白边，
 * 内容是「speed 图标 + 数字 + FPS」。默认关闭（和 Web 版一致：常驻 rAF 有合成开销）。
 */
@Composable
fun FpsPill(fps: Int, jank: Int = 0) {
    // ★★2026-11-10 颜色随帧率变（用户：「帧率胶囊的颜色变化你没做，加上」）
    //
    // 光有数字没用 —— "52" 是好是坏得心里有数才知道，而开这个开关的人
    // 就是想**一眼**看出卡不卡。所以按状态给色，且避开绿色和紫色（项目设计红线）：
    //   · 灰   fps 还没采到
    //   · 靛蓝 流畅：≥55 且这一秒没掉帧（品牌色，代表"正常"）
    //   · 橙   一般：≥40 或有零星掉帧（沿用 Web 的橙，代表"注意"）
    //   · 红   卡：<40 或掉帧 ≥3 次（代表"有问题"）
    // 用 animateColorAsState 过渡 320ms，数字每帧跳时底色不会闪。
    val target = when {
        fps <= 0 -> C.slate400
        fps >= 55 && jank == 0 -> C.indigo500
        fps >= 40 && jank < 3 -> Color(0xFFFB923C)
        else -> C.red500
    }
    val tone by androidx.compose.animation.animateColorAsState(
        targetValue = target,
        animationSpec = androidx.compose.animation.core.tween(320),
        label = "fpsTone"
    )
    Row(
        modifier = Modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
            .background(tone.copy(alpha = 0.38f))
            .border(
                1.dp, Color.White.copy(alpha = 0.50f),
                androidx.compose.foundation.shape.RoundedCornerShape(50)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            androidx.compose.material.icons.Icons.Filled.Speed, null,
            tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            // 帧率 · 掉帧数（>0 才有意义，平时不显示，免得一直闪）
            if (fps <= 0) "--" else if (jank > 0) "$fps · $jank" else fps.toString(),
            fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White,
            style = androidx.compose.ui.text.TextStyle(
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )
        )
        Spacer(Modifier.width(3.dp))
        Text(
            "FPS", fontSize = 10.sp, color = Color.White.copy(alpha = 0.75f),
            style = androidx.compose.ui.text.TextStyle(
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )
        )
    }
}

/**
 * 帧率 + 卡顿统计（2026-11-05 增强）
 *
 * 只显示 FPS 是不够的：56fps 和 "每秒卡 3 下、每下 40ms" 体感完全不同，
 * 但平均帧率可能一样。所以额外统计**掉帧数**（单帧 > 32ms ≈ 掉 2 帧以上）。
 *
 * 打开「显示帧率」后胶囊会显示 `52 · 3`：左边帧率，右边这一秒里掉了几次。
 * 用户报"卡"的时候，这个数字比"感觉有点卡"有用得多。
 *
 * 关闭时不挂任何循环（零开销）。
 */
data class FpsStat(val fps: Int = 0, val jank: Int = 0)

@Composable
fun rememberFps(enabled: Boolean): Int = rememberFpsStat(enabled).fps

@Composable
fun rememberFpsStat(enabled: Boolean): FpsStat {
    var stat by remember { mutableStateOf(FpsStat()) }
    androidx.compose.runtime.LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        var frames = 0
        var jank = 0
        var last = 0L
        var windowStart = 0L
        while (true) {
            androidx.compose.runtime.withFrameNanos { t ->
                frames++
                if (windowStart == 0L) { windowStart = t; last = t }
                if (last > 0L && t - last > 32_000_000L) jank++
                last = t
                if (t - windowStart >= 1_000_000_000L) {
                    stat = FpsStat(frames, jank)
                    frames = 0
                    jank = 0
                    windowStart = t
                }
            }
        }
    }
    return stat
}
