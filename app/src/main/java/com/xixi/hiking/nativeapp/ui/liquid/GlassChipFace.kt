package com.xixi.hiking.nativeapp.ui.liquid

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

/**
 * ★2026-12-07 从 LiquidGlass.kt 抽出来的「玻璃面皮」。
 *
 * 就是 `drawBackdrop(onDrawSurface = ...)` 里那一段：本体膜色、强调色浸润、轮廓暗线、
 * 第二层玻璃（内缩棱 + 内层反光）、外沿内壁反光。
 *
 * 为什么抽：LiquidGlass.kt 到了 sizeguard 的 1500 行上限，这段是最大的一块纯绘制逻辑，
 * 跟 Compose 状态完全解耦，挪出来最干净，也方便单独调数值。
 *
 * @param isDark  深色主题
 * @param pressed 按下（膜色更亮 + 轮廓更深）
 * @param strong  主操作（膜/棱更厚）
 * @param enabled 禁用时整体压淡
 * @param tint    强调色浸润；null = 纯中性玻璃
 * @param corner  圆角 dp
 * @param pill    true 时按高度一半算圆角（胶囊）
 */
internal fun DrawScope.drawChipFace(
    isDark: Boolean,
    pressed: Boolean,
    strong: Boolean,
    enabled: Boolean,
    tint: Color?,
    corner: Int,
    pill: Boolean
) {
// ★本体要"薄"：玻璃的厚度靠边缘折射 + 棱 + 内壁，不靠一块白。
//   用户连着两轮说"还不够透明"，所以这里一路压到 0.10 —— 几乎是清水。
val a = when {
    pressed -> 0.18f   // 凸显：稍微亮一点就够了，亮太多就成白片
    strong -> 0.10f
    else -> 0.08f
} * (if (enabled) 1f else 0.55f)
// 本体：上亮下暗 = 有厚度
drawRect(
    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
        0f to (if (isDark) Color(0xFF3A4A66) else Color.White).copy(alpha = a + 0.06f),
        0.5f to (if (isDark) Color(0xFF3A4A66) else Color.White).copy(alpha = a),
        1f to (if (isDark) Color(0xFF223047) else Color(0xFFDDE6F5)).copy(alpha = a + 0.04f)
    )
)
// 强调色浸润（选中态不传 tint = 纯中性玻璃色）
if (tint != null) {
    val ta = (if (strong) 0.14f else 0.08f) *
        (if (pressed) 1.35f else 1f) *
        (if (enabled) 1f else 0.5f)
    drawRect(
        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
            0f to tint.copy(alpha = ta * 0.5f),
            1f to tint.copy(alpha = ta)
        )
    )
}

// ★★轮廓暗线（2026-11-02）：白玻璃压在**白色弹窗**上会整块隐身 ——
//   只剩一圈极淡的白边，看起来像"没有按钮"（本地备份弹窗里的
//   「现在备份一份」就是这个毛病）。
//   加一道 1dp 的淡暗轮廓把形状"扣"出来，白描边才像高光。
val outlineR = androidx.compose.ui.geometry.CornerRadius(
    if (pill) size.height / 2f else corner.dp.toPx(),
    if (pill) size.height / 2f else corner.dp.toPx()
)
drawRoundRect(
    color = Color.Black.copy(
        // 深色主题下 0.24 会把轮廓压成一条亮白线（暗底上的暗线反而显眼），收到 0.16
        alpha = (if (isDark) 0.16f else 0.09f) * (if (enabled) 1f else 0.5f)
    ),
    cornerRadius = outlineR,
    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
)

// ══ 第二层玻璃 ═══════════════════════════════════════
//   内缩 2dp 再画一个小一圈的胶囊棱（亮） + 更里面一道极淡的反光。
//   这两笔就是"玻璃叠玻璃"的观感来源：看得到里面还有一层轮廓。
val h = size.height
val inset = (2f * density).coerceAtMost(h * 0.16f)
if (inset > 0f && size.width > inset * 2.5f) {
    val w = size.width - inset * 2f
    val ih = h - inset * 2f
    // 内层形状跟外层一致：胶囊 or 圆角
    val ir = if (pill) ih / 2f else (corner.dp.toPx() - inset).coerceAtLeast(0f)
    val irc = androidx.compose.ui.geometry.CornerRadius(ir, ir)
    val tl = androidx.compose.ui.geometry.Offset(inset, inset)
    val isz = androidx.compose.ui.geometry.Size(w, ih)
    // ① 内层棱：上沿更亮，下沿保持一点（玻璃有朝向）
    //    ★亮度收到 0.34：原来 0.62 会和外面两道反光叠成三圈白边
    drawRoundRect(
        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
            0f to Color.White.copy(alpha = if (isDark) 0.14f else 0.34f),
            0.45f to Color.White.copy(alpha = if (isDark) 0.04f else 0.09f),
            1f to Color.White.copy(alpha = if (isDark) 0.06f else 0.15f)
        ),
        topLeft = tl,
        size = isz,
        cornerRadius = irc,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.8f * density)
    )
    // ② 内层膜的极淡反光：越往里越透明，做出"厚度"
    drawRoundRect(
        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
            0f to Color.White.copy(alpha = if (isDark) 0.05f else 0.14f),
            0.5f to Color.Transparent
        ),
        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
        size = androidx.compose.ui.geometry.Size(w, ih * 0.55f),
        cornerRadius = irc
    )
}

// ══ 外沿的内壁反光（2026-11-02「反射再多一点」）══════════
//   按钮小，所以只做一圈 2.5dp 的渐变描边：顶部最亮、底部留一点地面反射。
//   这一笔 + 库的 Highlight（贴最外沿）叠起来，边缘才有"厚玻璃棱"的双层反光。
val or = androidx.compose.ui.geometry.CornerRadius(
    if (pill) size.height / 2f else corner.dp.toPx(),
    if (pill) size.height / 2f else corner.dp.toPx()
)
drawRoundRect(
    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
        0.00f to Color.White.copy(alpha = if (isDark) 0.14f else 0.26f),
        0.35f to Color.White.copy(alpha = if (isDark) 0.03f else 0.06f),
        1.00f to Color.White.copy(alpha = if (isDark) 0.08f else 0.14f)
    ),
    cornerRadius = or,
    // ★1.5dp：小按钮上再厚就成白圈了
    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f * density)
)
}
