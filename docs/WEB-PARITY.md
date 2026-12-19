# Web ⇄ 原生 功能对齐表

> 自动生成：`python tools/webfeature.py --md docs/WEB-PARITY.md`
> 判定表是人工整理的（web 的弹窗全在 JS 里拼，纯字符串匹配跑不通）；
> 脚本负责校验「原生关键字」是否还在，代码一变就会报「文档过期」。

| # | 模块 | 功能 | Web 入口 | 状态 | 说明 |
|---|---|---|---|---|---|
| 1 | 其他 | 液态玻璃 / 模糊 | `backdrop-filter` | ⚠️ 有差异 | web 用 CSS；原生用 AGSL/RenderEffect，低版本降级 |
| 2 | 其他 | 安装包完整性校验 | `ResGuard` | ⚠️ 有差异 | web 校验资源哈希；原生校验签名指纹（更硬） |
| 3 | 关于 | GitHub / 官网入口 | `GitHub` | — 故意不做 | 2026-11-04 用户要求删除 |
| 4 | 其他 | PWA 安装引导 | `beforeinstallprompt` | — 故意不做 | 原生不需要 |
| 5 | 其他 | Service Worker 离线缓存 | `sw.js` | — 故意不做 | 原生本身就是离线应用 |
| 6 | 设置 | 同步教程演示 | `showSyncDemoModal` | — 故意不做 | web 给第一次绑定的人看图文步骤；原生用「去导入/云端」引导卡代替，不做图文教程 |
| 7 | 关于 | 隐私政策 | `showPrivacyPolicyModal` | ✅ | 11 条，与 web 同文 |
| 8 | 关于 | 免责声明 | `showDisclaimerModal` | ✅ | 11 条 |
| 9 | 关于 | 更新日志（全版本可展开） | `showChangelogModal` | ✅ |  |
| 10 | 关于 | 支持作者（收款码） | `showSupportModal` | ✅ |  |
| 11 | 分享 | 分享卡（1080×1440） | `generateShareCard` | ✅ | 保存到相册 |
| 12 | 分享 | 回忆册 HTML（随完整备份） | `buildMemoirHtml` | ✅ |  |
| 13 | 概览 | 四张统计卡（里程/海拔/座数/时长） | `overview 统计区` | ✅ |  |
| 14 | 概览 | 里程碑卡（17 档进度） | `showMilestoneSummary` | ✅ |  |
| 15 | 概览 | 里程碑一览弹窗 | `showMilestoneList` | ✅ |  |
| 16 | 概览 | 里程碑达成庆祝（彩屑 + 提示） | `showMilestoneCelebration` | ✅ | 2026-11-05 已实现（MainActivity 里程碑基线比对 + 撒彩屑 + 「达成：xxx」）；此前判 miss 是证据表漏填 |
| 17 | 概览 | 热力图（按月/日，色阶） | `app-data-heatmap.js` | ✅ |  |
| 18 | 概览 | 热力图年月选择器 | `openHmYmPicker` | ✅ | 选年不关、选月才关 |
| 19 | 概览 | 热力图点某天看当天记录 | `showHeatmapDayDetail` | ✅ |  |
| 20 | 概览 | 年度回顾 | `openYearReview` | ✅ |  |
| 21 | 概览 | 年度回顾「和去年比」 | `和去年比` | ✅ |  |
| 22 | 概览 | 备份提醒卡（超 30 天） | `backupHintGo` | ✅ |  |
| 23 | 概览 | 未备份时的引导卡 | `guideOverview` | ✅ |  |
| 24 | 法务 | 首次同意（勾选 + 暂不同意） | `showLegalConsentModal` | ✅ |  |
| 25 | 法务 | 条款版本变更后重新同意 | `LEGAL_VERSION` | ✅ |  |
| 26 | 计划 | 列表 / 日历视图切换 | `togglePlansView` | ✅ |  |
| 27 | 计划 | 日历（有行程的日子标点） | `app-data-plans.js 日历` | ✅ |  |
| 28 | 计划 | 新增计划 | `addPlannedTripBtn` | ✅ |  |
| 29 | 计划 | 计划详情 | `openPlannedDetailModal` | ✅ |  |
| 30 | 计划 | 计划完成 → 转成记录 | `showConfirmCompleteModal` | ✅ | 转记录后撒彩屑 |
| 31 | 计划 | 计划延期 | `延期` | ✅ |  |
| 32 | 计划 | 批量选择 / 批量删除 | `togglePlannedBatchMode` | ✅ |  |
| 33 | 计划 | 过期标记 | `已过期` | ✅ |  |
| 34 | 记录 | 列表 / 卡片视图切换 | `recordsViewToggleBtn` | ✅ |  |
| 35 | 记录 | 按名称/时间排序 | `sortField` | ✅ |  |
| 36 | 记录 | 分页（每页条数可调） | `pagePrevBtn` | ✅ |  |
| 37 | 记录 | 批量选择 / 批量删除 | `toggleBatchMode` | ✅ |  |
| 38 | 记录 | 新增记录 | `addBtn` | ✅ |  |
| 39 | 记录 | 记录详情 | `openRecordDetailModal` | ✅ | 原生四个按钮：编辑/删除/分享/关闭 |
| 40 | 记录 | 编辑记录（含照片） | `app-data-detail.js` | ✅ |  |
| 41 | 记录 | 删除二次确认 | `showDeleteConfirmModal` | ✅ |  |
| 42 | 记录 | 全局搜索（滚动才出现） | `globalSearchBar` | ✅ |  |
| 43 | 记录 | 首条记录庆祝提示 | `showFirstRecordTip` | ✅ | 2026-11-05 已实现（首条记录撒彩屑 + 「第一笔已记下」，示例数据不算）；此前判 miss 是证据表漏填 |
| 44 | 记录 | 山册（按山聚合卡片） | `山册` | ✅ |  |
| 45 | 记录 | 山册：连接同一座山 | `openMtnMergeDialog` | ✅ |  |
| 46 | 记录 | 山册：整卡改名 | `showEditTitleModal` | ✅ |  |
| 47 | 记录 | 照片灯箱（预览态） | `openPhotoLightbox` | ✅ | 预览只有保存到相册 |
| 48 | 记录 | 灯箱删除照片（编辑态） | `lb-delete` | ✅ |  |
| 49 | 记录 | 灯箱左右滑动 / 缩放 | `lbStep` | ✅ |  |
| 50 | 设置 | 导入数据 | `importBtn` | ✅ | 支持 zip / json / html |
| 51 | 设置 | 导出纯数据备份 | `showExportModal` | ✅ |  |
| 52 | 设置 | 导出完整备份（含照片+回忆册） | `buildFullBackupZip` | ✅ |  |
| 53 | 设置 | 导出诊断报告 | `exportDiagnostics` | ✅ |  |
| 54 | 设置 | 本地自动备份（留 7 份） | `showManageBackupsModal` | ✅ |  |
| 55 | 设置 | 本地备份恢复 / 删除 | `restoreFromFile` | ✅ |  |
| 56 | 设置 | 云端备份列表（只留 2 份） | `showManageBackupsModal 云端` | ✅ |  |
| 57 | 设置 | 网盘绑定 / 解绑 / 测试连接 | `openSyncBindModal` | ✅ |  |
| 58 | 设置 | 同步状态（上次同步时间/连接结果） | `showSyncStatusModal` | ✅ | 2026-11-05 已实现（设置页「同步状态」弹窗，显示上次时间/动作/结果）；入口并入「自动同步」栏；此前判 miss 是证据表漏填 |
| 59 | 设置 | 数据管理说明 | `showDataInfoModal` | ✅ | 原生单按钮 |
| 60 | 设置 | 抹掉所有足迹（两步确认） | `wipeAll` | ✅ |  |
| 61 | 设置 | 照片占用（缓存清理） | `openPhotoUsageDetailModal` | ✅ |  |
| 62 | 设置 | 每页条数 | `pageSize` | ✅ |  |
| 63 | 设置 | 标题改名 | `showEditTitleModal` | ✅ |  |
| 64 | 设置 | 外观模式（跟随系统/浅/深） | `跟随系统外观模式` | ✅ |  |
| 65 | 设置 | 显示帧率 | `显示帧率` | ✅ |  |
| 66 | 设置 | 震动反馈 | `震动反馈` | ✅ |  |
| 67 | 设置 | 检测更新（只认原生包） | `checkUpdate` | ✅ |  |
| 68 | 设置 | 通知权限入口 | `通知权限未开启` | ✅ |  |
| 69 | 设置 | 计划提醒（当天通知） | `showSystemNotification` | ✅ |  |

## 统计

- 一致 **63** 项
- 有差异 **2** 项
- 未做 **0** 项
- 故意不做 **4** 项
