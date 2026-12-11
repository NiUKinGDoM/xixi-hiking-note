package com.xixi.hiking.nativeapp.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

/**
 * ★通知（对齐 Web 版的「计划提醒 / 备份提醒」）
 *
 * Web 版在打开 App 时用 Notification API 弹两条：
 *   · 今天有计划 → 「今天有 1 个计划：XXX」
 *   · 超过 30 天没备份 → 「该备份了」
 * 原生版之前完全没有通知，所以设置页那条「通知权限」也就无从谈起 ——
 * 现在补上最小可用的一套：一个渠道 + 两条提醒 + 权限状态。
 *
 * 一天最多打扰一次（KEY_NOTIFY_DAY 记日期），不给用户刷屏。
 */
object Notifier {

    private const val CHANNEL_ID = "xixi_reminders"
    private const val CHANNEL_NAME = "提醒"
    const val KEY_NOTIFY_DAY = "notify_last_day"
    /** 渠道配置版本号：改了 importance 就 +1，强制删旧渠道重建 */
    private const val CHANNEL_VERSION = 2
    private const val KEY_CHANNEL_VERSION = "notify_channel_version"
    /** 权限弹窗只主动问一次，问过就不再骚扰（拒绝的话设置页还有入口） */
    internal const val KEY_PERM_ASKED = "notify_perm_asked"

    /** 有没有发通知的权限（Android 13+ 需要用户授权） */
    fun canPost(ctx: Context): Boolean =
        if (Build.VERSION.SDK_INT >= 33) {
            ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        }

    internal fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // ★2026-12-11：渠道一旦建成，importance 就再也改不了（Android 硬限制）。
        //   老用户手机上还是旧版 DEFAULT 渠道（只进通知栏不弹横幅）——
        //   用 CHANNEL_VERSION 做标记，版本变了就删旧渠道重建，横幅才会生效。
        val old = nm.getNotificationChannel(CHANNEL_ID)
        if (old != null) {
            if (Prefs.getInt(ctx, KEY_CHANNEL_VERSION, 0) >= CHANNEL_VERSION) return
            nm.deleteNotificationChannel(CHANNEL_ID)
        }
        Prefs.setInt(ctx, KEY_CHANNEL_VERSION, CHANNEL_VERSION)
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "计划到期与备份提醒"
                // ★2026-12-11 用户：「手机上的通知弹窗也得做出来」。
                //   IMPORTANCE_DEFAULT 只进通知栏、不弹横幅；HIGH 才是 heads-up 悬浮通知，
                //   小米/vivo 上才会以横幅形式浮在屏幕上（厂商叫"灵动岛/焦点通知"的那层，
                //   标准渠道能拿到的就是 heads-up）。锁屏也显示，免得手机放兜里看不到。
                setShowBadge(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                // ★★2026-12-04 补震动：原来渠道用 IMPORTANCE_DEFAULT 但没开震动，
                //   通知只有声音、手机不震 —— 用户说"该有的通知震动完整加上"。
                //   .enableVibration(true) 让渠道本身允许震动（用户仍可在系统设置里关）；
                //   长振一次（300ms）比系统默认短震更容易在口袋里感知到。
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300)
            }
        )
    }

    /**
     * 每天最多一次：今天有到期计划 / 太久没备份 → 发通知。
     *
     * 只在有权限时调用；任何异常都吞掉（通知失败不该影响打开 App）。
     */
    fun dailyReminders(ctx: Context, duePlans: List<String>, lastBackupAt: Long) {
        try {
            if (!canPost(ctx)) return
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(java.util.Date())
            if (Prefs.getString(ctx, KEY_NOTIFY_DAY, "") == today) return

            ensureChannel(ctx)
            var posted = false
            if (duePlans.isNotEmpty()) {
                val title = if (duePlans.size == 1) "今天有 1 个计划"
                else "今天有 ${duePlans.size} 个计划"
                post(ctx, 1001, title, "「${duePlans.first()}」" +
                    if (duePlans.size > 1) " 等 ${duePlans.size} 个" else "")
                posted = true
            }
            val stale = lastBackupAt == 0L ||
                System.currentTimeMillis() - lastBackupAt > 30L * 86_400_000L
            if (stale) {
                post(ctx, 1002, "该备份了", "已经超过 30 天没备份了")
                posted = true
            }
            if (posted) Prefs.setString(ctx, KEY_NOTIFY_DAY, today)
        } catch (t: Throwable) {
            android.util.Log.w("hiking", "通知发送失败（已忽略）", t)
        }
    }

    /**
     * 计划当天早上的提醒（由 [PlanAlarm] 的闹钟触发，**不需要 App 开着**）。
     *
     * 和 [dailyReminders] 的区别：那条是"打开 App 时顺手提一句"，
     * 这条是真正的定时提醒 —— 用户关着手机也能收到。
     */
    fun postPlanReminder(ctx: Context, planName: String) {
        try {
            if (!canPost(ctx)) return
            ensureChannel(ctx)
            val name = planName.ifBlank { "今天的计划" }
            post(ctx, 2001, "今天出发：$name", "记得看天气、带够水。回来记一条。")
        } catch (t: Throwable) {
            android.util.Log.w("hiking", "计划提醒发送失败（已忽略）", t)
        }
    }

    private fun post(ctx: Context, id: Int, title: String, text: String) {
        ensureChannel(ctx)
        val launch = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
        val pi = launch?.let {
            PendingIntent.getActivity(
                ctx, id, it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val n = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(com.xixi.hiking.nativeapp.R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            // ★2026-12-11：HIGH 才弹 heads-up 横幅（DEFAULT 只进通知栏，看不见）。
            //   类别设 REMINDER，让小米/vivo 按"提醒"归类、允许悬浮显示。
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            // ★2026-12-04：Android 8 以下没有渠道概念，震动要靠这里设；
            //   Android 8+ 以渠道为准，这里设了也不冲突。
            .setVibrate(longArrayOf(0, 300))
            .apply { if (pi != null) setContentIntent(pi) }
            .build()
        // ★2026-11-05 Lint 抓到：直接 notify 没有检查 POST_NOTIFICATIONS。
        //   Android 13+ 用户拒绝通知权限后，这里要么静默丢弃（看起来"提醒没生效"），
        //   要么在个别 ROM 上抛 SecurityException 把整个定时任务带崩。
        //   两道闸：系统开关关了不做、没授权不做；最后再用 try 兜一层。
        if (!NotificationManagerCompat.from(ctx).areNotificationsEnabled()) return
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                ctx, android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(ctx).notify(id, n)
        } catch (t: Throwable) {
            android.util.Log.w("hiking", "通知发送失败", t)
        }
    }
}

/**
 * ★2026-12-11：首次进 App 主动弹通知权限（Android 13+）。
 * 之前只在设置页藏了一行「通知权限未开启」，用户根本不会去点 ——
 * 表现就是"装了 App 从来没弹过权限、通知永远不来"。
 * 只问一次：问过（无论同意/拒绝）就写标记，不再骚扰；拒绝后设置页那行仍可手动开。
 */
@Composable
fun NotificationPermissionGate() {
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        UiPrefs.canNotify = Notifier.canPost(ctx)
        if (granted) runCatching { Notifier.ensureChannel(ctx) }
    }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            !Prefs.getBool(ctx, Notifier.KEY_PERM_ASKED, false) &&
            !Notifier.canPost(ctx)
        ) {
            Prefs.setBool(ctx, Notifier.KEY_PERM_ASKED, true)
            launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/**
 * 界面要跟的偏好（开关改了要立刻影响顶栏/点击手感）。
 *
 * 为什么单独放一个 object：设置页和主界面是兄弟组件，
 * 用回调一层层传要穿四五个函数；用 Compose 的 mutableStateOf 做单例，
 * 谁改谁生效，也不用担心 remember 读死。
 */
object UiPrefs {
    /** 顶栏显示实时帧率（Web 版默认关） */
    var showFps by mutableStateOf(false)

    /** 点击震动 */
    var haptic by mutableStateOf(true)

    /** 通知权限当前是否可用（设置页据此决定要不要显示那一行） */
    var canNotify by mutableStateOf(true)

    fun init(ctx: Context) {
        showFps = Prefs.getBool(ctx, Prefs.KEY_SHOW_FPS, false)
        haptic = Prefs.getBool(ctx, Prefs.KEY_HAPTIC, true)
        canNotify = Notifier.canPost(ctx)
    }
}

/**
 * ★2026-12-11：提醒不准时 / 被自启动限制时，给用户一个跳转入口。
 *
 * 第三方 App 没法真正绕过厂商的自启动限制 —— 能做的只有：
 *   ① 闹钟走 setAlarmClock（系统闹钟通道，已在 PlanAlarm 里做）
 *   ② 引导用户去系统设置里把本 App 加白名单 / 关电池优化
 * 厂商设置页没有公开标准，只能按 ROM 常见包名逐个试，全失败就落到应用详情页。
 */
object Autostart {
    /** 系统是否还在对本 App 做电池优化（true = 可能被限制，提醒会不准） */
    fun isOptimized(ctx: Context): Boolean = try {
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        pm != null && !pm.isIgnoringBatteryOptimizations(ctx.packageName)
    } catch (t: Throwable) {
        false   // 读不到就当没问题，别吓用户
    }

    /** 打开厂商自启动 / 电池设置；全失败落到应用详情页 */
    fun open(ctx: Context) {
        val roms = listOf(
            // 小米 / 红米：安全中心 → 自启动管理
            "com.miui.securitycenter" to "com.miui.permcenter.autostart.AutoStartManagementActivity",
            // vivo：i管家 → 自启动
            "com.vivo.abe" to "com.vivo.applicationbehaviormanager.ui.AutoStartManagerActivity",
            // 华为：手机管家
            "com.huawei.systemmanager" to "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
            // OPPO / 一加
            "com.coloros.safecenter" to "com.coloros.safecenter.permission.startup.StartupAppListActivity"
        )
        for ((pkg, cls) in roms) {
            try {
                val i = android.content.Intent().apply {
                    setClassName(pkg, cls)
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                ctx.startActivity(i)
                return
            } catch (t: Throwable) {
                // 这个 ROM 没有，试下一个
            }
        }
        // 兜底：应用详情页（用户能在里面找"电池/自启动"）
        try {
            val i = android.content.Intent(
                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:${ctx.packageName}")
            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
        } catch (t: Throwable) {
            android.util.Log.w("hiking", "打不开自启动设置", t)
        }
    }
}
