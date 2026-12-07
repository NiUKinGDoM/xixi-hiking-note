package com.xixi.hiking.nativeapp.ui.liquid

// ══════════════════════════════════════════════════════════════════
//  ★★2026-12-07：backdrop 2.0 的自定义 AGSL 集中放这里
//
//  为什么单独成文件：`LiquidGlass.kt` 已经 1600+ 行，被 sizeguard 判 ERROR。
//  这些 shader 是纯字符串常量，跟 Compose 代码没有耦合，挪出来最干净。
//
//  三条的共同约定：
//   · 都通过 `BackdropEffectScope.runtimeShaderEffect(key, shader, "content") { ... }` 挂进效果链
//   · `uniform shader content;` 是库传进来的采样图，名字必须跟 uniformShaderName 一致
//   · AGSL 是**设备现编**的，任何一条编不过都要 try-catch + 永久降级（见 LiquidGlass 的 *Broken 标记）
// ══════════════════════════════════════════════════════════════════

/**
 * ★★液态玻璃（Liquid Glass）—— 2026-11-02 换用 Kyant0/backdrop 库
 *
 * ── 为什么要换 ──────────────────────────────────────────────
 * 之前这套是手搓的：内容层用 GraphicsLayer 离屏录制，再拿 AGSL RuntimeShader 采样，
 * 坐标对齐、RenderEffect 链、三重降级全得自己算。能跑，但有两个死在根上的问题：
 *   ① 玻璃只能有一层 —— 浮层采样内容层，内容层里的卡片再采样就是递归（采样到自己）
 *   ② 每加一处玻璃都要重新调一遍折射/色散/高光参数，越调越像"磨砂塑料"
 *
 * backdrop 库（4.4k star，Compose 圈液态玻璃的事实标准）把这些做成了基础设施：
 *   · 背景 = 一个 [Backdrop] 对象（图层录制 / 纯 Canvas 绘制 / 组合）
 *   · 玻璃 = `Modifier.drawBackdrop(backdrop) { blur(); lens() }`
 *   · **可以嵌套**：玻璃自己能"导出"一份 backdrop 给里面的子级玻璃采样
 *
 * ── 三层 backdrop（这是整个视觉的地基，别乱动）──────────────
 *
 *   bgBackdrop      = CanvasBackdrop，纯背景（渐变 + 光斑）
 *                     → 页面里的卡片 / 按钮采样它。安全：不会折射到别的卡片。
 *
 *   contentBackdrop = LayerBackdrop，背景 + 全部页面内容
 *                     → 底栏、弹窗采样它。这是真·backdrop：滚到玻璃下面的记录
 *                       会被真实弯折 + 色散。
 *
 *   dialogBackdrop  = LayerBackdrop，弹窗自己导出的合成结果
 *                     → 弹窗**内部**的按钮采样它。所以按钮不会把弹窗背后的
 *                       18 行列表折进来（那才是最丑的效果）。
 *
 * ── 能力降级（库内置，不用管）────────────────────────────────
 *   · lens() 折射需要 API 33+（AGSL），低版本库内部直接 return
 *   · blur() 需要 API 31+，低版本同样 return
 *   · 都不可用时玻璃只剩 Highlight + 染色 —— 仍然是玻璃，只是没有像素级弯折
 *   · 应用侧不用写任何 if：传进去的 backdrop 为空时自动走 [emptyBackdrop]
 */
/**
 * ★★2.0 新能力：自定义 AGSL 挂进库的效果链（`BackdropEffectScope.runtimeShaderEffect`）。
 *
 * 干什么：只在**边缘**做一道极细的 RGB 分离（色散）+ 内侧提亮 —— 真实玻璃/棱镜的
 * 界面反射就是这样：中心通透，越贴边越能看见彩边和一圈亮。
 *
 * 为什么不用库自带的 `lens(chromaticAberration = true)`：那个是**折射带**上的色散，
 * 只作用在折射高度那一条；这个是**整块玻璃采样结果的边缘**，管的是外沿那一圈。
 * 两者叠加 = 折射带有色散、外沿还有一圈彩边，厚度感才立得住。
 *
 * 只在**按下**时挂上（见 liquidGlass 的 effects）：静止完全不跑这条 shader，
 * 零性能开销，也不会改静态截图基线。
 */
internal const val GLASS_RIM_CHROMA_AGSL = """
uniform shader content;
uniform float2 size;
uniform float2 shift;
uniform float intensity;

half4 main(float2 xy) {
    float2 c = size * 0.5;
    float2 d = abs(xy - c) / c;
    float e = max(d.x, d.y);
    // 0.78 → 1.0 才起效：只有贴边那一圈，中间保持完全清晰
    float rim = smoothstep(0.78, 1.0, e);
    float2 s = shift * rim;
    half4 base = content.eval(xy);
    half4 sr = content.eval(xy + s);
    half4 sb = content.eval(xy - s);
    half3 rgb = half3(sr.r, base.g, sb.b);
    half lift = half(rim * intensity);
    rgb = rgb + half3(lift);
    return half4(rgb, base.a);
}
"""

/**
 * ★★2.0 新能力：玻璃表面的**极淡磨砂颗粒**（用户 2026-12-07 选定）。
 *
 * 为什么用 shader 而不是贴图：
 *   · 噪点坐标是**屏幕像素坐标**（floor(xy)），不随背后的内容滚动 ⇒ 颗粒"长在玻璃上"，
 *     而不是"背景变脏了"。贴图平铺反而需要处理偏移和缩放。
 *   · 每像素一次 hash（sin + fract），比一次多采样便宜得多。
 *
 * 强度按 ±2% 亮度扰动（intensity 0.045）—— 正确距离下几乎看不见，
 * 凑近或大色块上会有一点沙感。**再高就显脏**，会破坏 CLEAN WHITE 的底子。
 */
internal const val GLASS_GRAIN_AGSL = """
uniform shader content;
uniform float2 size;
uniform float intensity;

float hash21(float2 p) {
    return fract(sin(dot(p, float2(12.9898, 78.233))) * 43758.5453);
}

half4 main(float2 xy) {
    half4 c = content.eval(xy);
    float n = hash21(floor(xy)) - 0.5;
    half3 rgb = c.rgb + half3(half(n * intensity));
    return half4(rgb, c.a);
}
"""

/**
 * 标题行的行高（玻璃的"实体"部分）。羽化带从这条线的下沿开始。
 *
 * ★2026-11-03 放大：46 → 50dp，标题 19 → 22sp。
 *   用户原话：「顶部的大标题横条太小太窄了，放大，字也放大」。
 *   22sp 不是随手取的 —— Web 在手机端就是这条规则（app.css:2071
 *   `@media(max-width:640px) { #appTitle { font-size:22px } }`），桌面端才是 18px。
 *   46dp 是照 19sp 小字配的；字涨到 22sp 后行高必须跟上，否则羽化带会咬到字底。
 */
