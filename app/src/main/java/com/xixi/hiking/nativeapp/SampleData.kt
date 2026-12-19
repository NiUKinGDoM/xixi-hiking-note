package com.xixi.hiking.nativeapp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xixi.hiking.nativeapp.data.PlannedTripEntity
import com.xixi.hiking.nativeapp.data.RecordEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 示例数据 + 占位页（2026-12-19 从 MainActivity 外移，纯数据与占位 UI，不碰主应用渲染）。
 *
 * 外移动机：MainActivity 曾长到 1483 行，逼近 sizeguard 的 1500 红线。
 * 这几个函数与 Activity 生命周期无关，独立成文件可维护且不改任何行为。
 *
 * ★sampleRecords/samplePlans 保持 internal + 同包，StressTest 直接引用无需改。
 */

@Composable
internal fun PlaceholderScreen(title: String, desc: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

internal fun sampleRecords(): List<RecordEntity> {
    val now = System.currentTimeMillis()
    val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    fun daysAgo(n: Int) = iso.format(Date(now - n * 86_400_000L))
    // ★2026-11-05 示例只留 **1 条记录 + 1 条计划**（用户要求）：
    //   以前灌 3 条，列表一打开像"别人的数据"；一条刚好演示排版，
    //   字段也填满（同行人 / 小日记都有），新用户一眼知道每个位置放什么。
    return listOf(
        RecordEntity(
            id = "seed-1",
            name = "太白山拔仙台",
            distance = 18.5,
            duration = 540,
            elevation = 1680,
            difficulty = 5,
            // ★2026-11-05 必须是 MoodOptions 里真实存在的值（开心/平静/兴奋/疲惫）。
            //   之前这里写了"累但值"—— 选择器里没有这个选项，用户打开编辑会发现
            //   四个心情格全都不亮，等于示例数据自相矛盾。示例的每个字段都必须是
            //   用户自己能选出来的值，否则就是假数据。
            mood = "疲惫",
            // 天气同理：只能是 晴/多云/阴/雨/雪（WeatherOptions）
            weather = "多云",
            companions = "老张、阿May",
            // textcheck:ok 示例数据正文（演示"小日记"字段填满是什么样），不是界面说明
            notes = "凌晨四点从下板寺出发，六点半赶上日出。风大，山顶零下，羽绒服没白带。",
            createdAt = daysAgo(3),
            updatedAt = daysAgo(3)
        )
    )
}

/** ★2026-11-05 示例计划（同样只留一条，字段填满） */
internal fun samplePlans(): List<PlannedTripEntity> {
    val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val planned = iso.format(Date(System.currentTimeMillis() + 3 * 86_400_000L))
    val created = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        .format(Date())
    return listOf(
        PlannedTripEntity(
            id = "seed-plan-1",
            name = "华山·西峰看日落",
            plannedDate = planned,
            location = "渭南·华阴",
            // textcheck:ok 示例数据正文，不是界面说明
            note = "下午两点上山，西峰看日落；带厚外套和头灯",
            difficulty = 4,
            createdAt = created,
            elevation = 2154
        )
    )
}
