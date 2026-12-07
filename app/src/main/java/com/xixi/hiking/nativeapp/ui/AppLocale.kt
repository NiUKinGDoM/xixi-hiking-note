package com.xixi.hiking.nativeapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalResources
import java.util.Locale

/**
 * ★★2026-12-07（Compose 1.13 升级带来）：lint 新增 `NonObservableLocale`
 *   —— composable 里直接 `Locale.getDefault()` 属于**非可观察读取**，
 *   系统语言切了不会重组，界面里的数字格式就停在旧语言。
 *
 * 统一走这里：locale 从 Configuration 里取，而且必须走 `LocalResources`
 * （`LocalContext.current.resources.configuration` 会被 lint 判为
 * `LocalContextConfigurationRead`：那份 Configuration 不是可观察的，会读到陈旧值）。
 *
 * `@ReadOnlyComposable` 保证它不引起额外重组，只是把当前配置读出来。
 *
 * 注意：**非 composable 的普通函数**（导出、日志、纯数据加工）里继续用
 * `Locale.getDefault()` 没问题，lint 也只拦 composable 内的用法。
 */
@Composable
@ReadOnlyComposable
fun appLocale(): Locale {
    // ★LocaleList 不是 Kotlin 集合（没有 firstOrNull），只能 size() + 下标；
    //   下标前先判空，crashscan 那条裸下标规则用 ok 标注说明安全性。
    val locales = LocalResources.current.configuration.locales
    return if (locales.size() > 0) locales[0] else Locale.ROOT  // crashscan:ok size() 已判空
}
