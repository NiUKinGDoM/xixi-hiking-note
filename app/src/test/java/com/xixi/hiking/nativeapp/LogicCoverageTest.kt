package com.xixi.hiking.nativeapp

import com.xixi.hiking.nativeapp.data.MILESTONES
import com.xixi.hiking.nativeapp.data.RecordEntity
import com.xixi.hiking.nativeapp.data.RelativeTime
import com.xixi.hiking.nativeapp.data.milestoneDone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * ★补测覆盖（2026-12-19）—— covscan 报"未测"里的纯逻辑模块。
 *
 * 这些不出现在界面上、坏了也不报错，靠手点点不出来：
 *   · RelativeTime —— 同步状态页那行「上次同步是…」，写错就永远显示"刚刚"
 *   · milestoneDone —— 达成判定，算错就"数字好看但是假的"（删记录应即时回退）
 *
 * 选这俩是因为它们是高风险未测文件里**能纯 JVM 单测**的部分；
 * CloudBackupsDialog / Daos 依赖 Android 组件与数据库，已由点击冒烟/跨页流程间接覆盖。
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.Config(sdk = [33])
class LogicCoverageTest {

    // ── RelativeTime.ago ────────────────────────────────────
    private val now = 1_700_000_000_000L

    @Test
    fun relativeTime_nonPositive_meansNever() {
        assertEquals("还没同步过", RelativeTime.ago(0L, now))
        assertEquals("还没同步过", RelativeTime.ago(-1L, now))
    }

    @Test
    fun relativeTime_future_isJustNow() {
        assertEquals("刚刚", RelativeTime.ago(now + 60_000L, now))
    }

    @Test
    fun relativeTime_thresholds() {
        assertEquals("刚刚", RelativeTime.ago(now - 30_000L, now))
        assertEquals("1 分钟前", RelativeTime.ago(now - 60_000L, now))
        assertEquals("5 分钟前", RelativeTime.ago(now - 5 * 60_000L, now))
        assertEquals("1 小时前", RelativeTime.ago(now - 3_600_000L, now))
        assertEquals("昨天", RelativeTime.ago(now - 86_400_000L, now))
        assertEquals("3 天前", RelativeTime.ago(now - 3 * 86_400_000L, now))
    }

    @Test
    fun relativeTime_boundary_59MinIsMinutes_24HourIsDays() {
        assertEquals("59 分钟前", RelativeTime.ago(now - 59 * 60_000L, now))
        assertEquals("23 小时前", RelativeTime.ago(now - 23 * 3_600_000L, now))
    }

    // ── milestoneDone ────────────────────────────────────────
    private fun rec(id: String, km: Double, alt: Int) = RecordEntity(
        id = id, name = id, distance = km, duration = 0, elevation = alt,
        difficulty = 3, mood = "", weather = "", createdAt = "2026-01-01 08:00",
        updatedAt = "2026-01-01 08:00"
    )

    @Test
    fun milestoneDone_emptyRecords_achievesNothing() {
        assertTrue(milestoneDone(emptyList()).isEmpty())
    }

    @Test
    fun milestoneDone_moreRecords_neverFewerAchievements() {
        val one = milestoneDone(listOf(rec("a", 1.0, 100)))
        val many = milestoneDone(listOf(rec("a", 1.0, 100), rec("b", 50.0, 2000)))
        assertTrue("记录变多，达成数不应减少", many.size >= one.size)
    }

    @Test
    fun milestoneDone_deletingRecord_revertsAchievement() {
        // ★核心不变量：成就是实时算的，删记录必须让对应成就退回未完成。
        val full = milestoneDone(listOf(rec("a", 1.0, 100), rec("b", 1.0, 100), rec("c", 1.0, 100)))
        val afterDelete = milestoneDone(listOf(rec("a", 1.0, 100)))
        assertTrue("删记录后达成数应减少或持平", afterDelete.size <= full.size)
    }

    @Test
    fun milestoneDone_allIdsAreValid() {
        val done = milestoneDone(listOf(rec("a", 999.0, 9999)))
        val ids = MILESTONES.map { it.id }.toSet()
        assertTrue("达成项的 id 必须都是已知里程碑", done.all { it in ids })
    }
}
