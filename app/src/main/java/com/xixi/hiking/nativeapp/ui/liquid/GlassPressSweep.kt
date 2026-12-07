package com.xixi.hiking.nativeapp.ui.liquid

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * ★★2.0 新能力（用户 2026-12-07 选定）：`onDrawFront` —— 画在玻璃内容**之上**的那一层。
 * 手指按下的瞬间，一道窄亮带斜着扫过玻璃；松手快速淡掉。
 *
 * ● 为什么用 State + LaunchedEffect，而不是 animateFloatAsState 直接喂给 lambda：
 *   `onDrawFront` 的 lambda 是 `drawBackdrop` 的 element 参数。若 lambda 每帧换实例，
 *   element.equals 判不等 ⇒ 每帧 invalidateDrawCache ⇒ **每帧重建一遍 RenderEffect**，
 *   一个小按钮就能把整个界面拖卡。所以 lambda 用 remember 固定、捕获的是稳定的 state 对象，
 *   进度值在 **draw 阶段**读 —— 只触发重绘，不重组、不重算效果链。
 *
 * ● 为什么这条光带只在按下时跑：静止时 sweep 停在 0，`if (p > 0.004f)` 直接跳过，
 *   一帧也就一次比较的开销；同时静态截图基线不会被它污染。
 *
 * @param pressed 当前是否按住
 * @param isDark  深浅主题（决定光带峰值亮度：浅色 0.30 / 深色 0.16）
 */
@Composable
internal fun rememberPressSweep(pressed: Boolean, isDark: Boolean): DrawScope.() -> Unit {
    val sweep = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(pressed) {
        if (pressed) {
            sweep.floatValue = 0f
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            ) { v, _ -> sweep.floatValue = v }
        } else if (sweep.floatValue > 0f) {
            // 松手：快速淡掉，别在玻璃上留一道残光
            // ★注意 animate 的第三个位置参数是 initialVelocity: Float，不是 animationSpec
            animate(
                initialValue = sweep.floatValue,
                targetValue = 0f,
                animationSpec = tween(durationMillis = 140)
            ) { v, _ -> sweep.floatValue = v }
        }
    }

    return remember(isDark) {
        {
            val p = sweep.floatValue
            // 扫出去之后就没必要再画（也顺手挡住 1f 时的残留）
            if (p > 0.004f && p < 0.996f) {
                val w = size.width
                val band = w * 0.34f
                // 从左外侧扫到右外侧
                val cx = -0.6f * w + 2.2f * w * p
                // ★亮度上限贴着"膜"走：浅色 0.30 / 深色 0.16。
                //   再高就会在胶囊上扫出一道白杠，比玻璃本身还抢眼。
                val peak = if (isDark) 0.16f else 0.30f
                drawRect(
                    brush = Brush.linearGradient(
                        0f to Color.White.copy(alpha = 0f),
                        0.5f to Color.White.copy(alpha = peak),
                        1f to Color.White.copy(alpha = 0f),
                        start = Offset(cx - band, 0f),
                        end = Offset(cx + band, size.height)
                    )
                )
            }
        }
    }
}
