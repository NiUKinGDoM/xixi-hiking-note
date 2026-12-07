// ★「XiXiの徒步小记」原生版 —— 顶层构建脚本
// 与 hiking-app3（Capacitor + WebView）完全独立，两条线并行互不影响。
//
// ★2026-11-02 工具链升级（为了接 Kyant0/backdrop 液态玻璃库）：
//   Kotlin 1.9.24 → 2.2.21   —— 库是 Kotlin 2.2 编译的，1.9 读不了它的 metadata
//   AGP    8.2.1  → 8.9.3    —— compileSdk 36 正式支持
//   Gradle 8.2.1  → 8.11.1   —— AGP 8.9 的最低要求
//   Compose 1.7.2 → 1.9.5    —— 库的 runtime 依赖（BOM 2025.11.01）
//   ★Kotlin 2.x 起 Compose 编译器是独立插件（org.jetbrains.kotlin.plugin.compose），
//     不再用 composeOptions.kotlinCompilerExtensionVersion（那个字段已废弃）。
//
// ★★2026-12-07 工具链再升一档（为了接 backdrop 2.0.2 / Compose 1.13.1）：
//   AGP    8.9.3  → 9.5.3    —— 2.0.2 的 AAR 元数据要求 AGP ≥ 9.1、compileSdk ≥ 37.2
//   Gradle 8.11.1 → 9.9.3    —— AGP 9.5 的最低要求是 Gradle 9.6
//   Kotlin 2.2.21 → 2.4.21   —— 2.0.2 是 Kotlin 2.4.21 编译的，老编译器读不了 metadata
//   KSP    2.2.21-2.0.5 → 2.3.15（KSP 从 2.3.0 起改成独立版本号，不再跟 Kotlin 版本号绑）
//   Compose 1.9.5 → 1.13.1（BOM 2026.12.00），compileSdk 36 → 37.2（compileSdkMinor = 2）
//   ★★AGP 9 起 Kotlin 支持内置：**不能**再 apply `org.jetbrains.kotlin.android`，
//     否则报 "no longer required for Kotlin support since AGP 9.0" 直接失败。
//   ★AGP 9 移除了 android.kotlinOptions，jvmTarget 改在 app 的 kotlin.compilerOptions 里写。
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
}
