# 代码地图（自动生成，勿手改）

`python tools/map.py` 重新生成；`python tools/map.py --check` 校验是否过期。

| 文件 | 行数 | 主要声明 |
|---|---|---|
| `MainActivity.kt` | 1422 | `androidx`、`AppRoot` |
| `SampleData.kt` | 93 | `PlaceholderScreen`、`sampleRecords`、`samplePlans` |
| `data/ApkDownloader.kt` | 363 |  |
| `data/BackupExport.kt` | 261 |  |
| `data/BackupParser.kt` | 384 | `parseWebDav`、`readDavConfig`、`normalizeDavUrl`、`decPwd` |
| `data/ContextExt.kt` | 21 | `Context` |
| `data/CrashGuard.kt` | 255 |  |
| `data/Daos.kt` | 193 | `buildDatabase` |
| `data/Entities.kt` | 41 |  |
| `data/GallerySaver.kt` | 103 |  |
| `data/Integrity.kt` | 99 |  |
| `data/IntegrityPin.kt` | 18 |  |
| `data/LocalBackup.kt` | 125 |  |
| `data/MemoirHtml.kt` | 235 |  |
| `data/Milestones.kt` | 236 | `itemsOf`、`normalizePeakName`、`normWeather`、`parseRecordDate`、`milestoneStats`、`milestoneProgress`、`milestoneDone`、`milestoneProgressText` |
| `data/MtnMerge.kt` | 115 |  |
| `data/Net.kt` | 38 |  |
| `data/Notifier.kt` | 282 | `NotificationPermissionGate` |
| `data/Photo.kt` | 159 |  |
| `data/PhotoMaintenance.kt` | 90 |  |
| `data/PlanAlarm.kt` | 206 |  |
| `data/Prefs.kt` | 81 |  |
| `data/RelativeTime.kt` | 32 |  |
| `data/SecretBox.kt` | 101 |  |
| `data/Trace.kt` | 77 |  |
| `data/Updater.kt` | 310 |  |
| `data/WebDavClient.kt` | 509 |  |
| `ui/AppChrome.kt` | 1092 | `pillScale`、`TabsItems`、`GlassBottomBar`、`featherAlpha`、`featherBrush`、`TopGlassBar`、`FpsPill`、`rememberFps` … |
| `ui/AppLocale.kt` | 30 | `appLocale` |
| `ui/Aurora.kt` | 206 | `AuroraLayer`、`Spot`、`seg`、`smooth` |
| `ui/Confetti.kt` | 116 | `ConfettiOverlay` |
| `ui/Glass.kt` | 113 | `glassPanel` |
| `ui/GlassOverlay.kt` | 768 | `GlassOverlay`、`GlassOverlayImpl`、`OverlayBody` |
| `ui/GlassPickers.kt` | 549 | `GlassDateTimePicker`、`StepArrow`、`RepeatButton`、`Stepper`、`MoodWeatherPicker`、`PickerField`、`parseToCalendar`、`emojiOf` |
| `ui/GlassWidgets.kt` | 401 | `GlassTextField`、`GlassButton`、`GlassConfirm`、`GlassSegmented`、`FieldLabel`、`DialogTitle`、`DialogMessage`、`DialogCloseBar` |
| `ui/GlobalSearchBar.kt` | 119 | `GlobalSearchBar` |
| `ui/LegalConsent.kt` | 294 | `LegalConsentScreen`、`LegalLinkLine`、`buildCheckText`、`buildStateTitle` |
| `ui/PageFab.kt` | 79 | `RegisterPageFab` |
| `ui/SafeTap.kt` | 147 | `safeClickable`、`safeCombinedClickable` |
| `ui/Toast.kt` | 189 | `AppToastHost` |
| `ui/liquid/GlassChipFace.kt` | 126 | `DrawScope` |
| `ui/liquid/GlassPressSweep.kt` | 79 | `rememberPressSweep` |
| `ui/liquid/GlassShaders.kt` | 121 |  |
| `ui/liquid/LiquidGlass.kt` | 1416 | `LiquidBackdropHost`、`liquidGlassSurface`、`glassBar`、`LocalDark`、`glassPill`、`androidx`、`glassStatic`、`staticGlassSurface` … |
| `ui/milestones/MilestoneListDialog.kt` | 268 | `MilestoneListDialog`、`MilestoneRow`、`MilestoneEntryCard` |
| `ui/overview/HeatmapView.kt` | 449 | `HeatmapCard`、`DayRecordRow`、`PickChip`、`fmt1`、`fmtDuration` |
| `ui/overview/OverviewScreen.kt` | 1045 | `OverviewScreen`、`YMChip`、`GuideLine`、`findTimeMachine`、`StatCard`、`fmtH`、`MiniStat`、`SoftErrChip` |
| `ui/overview/YearReviewDialog.kt` | 486 | `yearRecordsOf`、`ymd`、`calcYearStats`、`YearReviewDialog`、`MetricCard`、`durNum`、`durUnit`、`pctChange` … |
| `ui/overview/YearReviewImage.kt` | 183 |  |
| `ui/photos/PhotoLightbox.kt` | 617 | `PhotoLightbox`、`ZoomableImage`、`CircleButton`、`LightboxPill`、`shareOne`、`saveToGallery` |
| `ui/photos/Photos.kt` | 149 | `PhotoThumb`、`PhotoStrip`、`PhotoPickerGrid` |
| `ui/plans/PlanCalendarView.kt` | 460 | `PlanCalendarView`、`DayDetailHeader`、`PlanDetailRow`、`EmptyHint`、`cnDate`、`relBadge` |
| `ui/plans/PlanDetailDialog.kt` | 441 | `PlanDetailDialog`、`normalizePlanDate`、`displayPlanDate`、`PlanDueDialog` |
| `ui/plans/PlansScreen.kt` | 1022 | `PlansScreen`、`PlansGuideCard`、`PlanRow`、`SortArrow`、`PlanBadge`、`RowIconAction`、`daysBetween`、`RoundIconButton` … |
| `ui/records/MountainBookView.kt` | 839 | `ridgeOf`、`MountainBookView`、`MtnCard`、`MtnDrawer`、`DrawerPill`、`MtnMergeDialog`、`StatCell`、`diffNameOnly` … |
| `ui/records/RecordDetailDialog.kt` | 369 | `RecordDetailDialog`、`Pill`、`fmt1`、`fmtDur` |
| `ui/records/RecordEditDialog.kt` | 508 | `diffLabel`、`normalizeDateInput`、`RecordEditDialog`、`displayDateTime`、`exifDateTime` |
| `ui/records/RecordListScreen.kt` | 946 | `RecordListScreen`、`RecordRow`、`RoundIconButton`、`RecordsGuideCard`、`SmallPill`、`PagerButton`、`SortHeader` |
| `ui/settings/AboutDialogs.kt` | 939 | `Clause`、`LegalClauseCard`、`DocDialog`、`PrivacyPolicyDialog`、`DisclaimerDialog`、`ChangelogDialog`、`VersionBlock`、`parseChangelogBody` … |
| `ui/settings/CloudBackupsDialog.kt` | 288 | `CloudBackupsDialog` |
| `ui/settings/FullChangelog.kt` | 820 |  |
| `ui/settings/LocalBackupsDialog.kt` | 318 | `LocalBackupsDialog`、`agoText` |
| `ui/settings/PhotoUsageDialog.kt` | 312 | `PhotoUsageDialog`、`sizeParts` |
| `ui/settings/SettingsComponents.kt` | 413 | `indigoColor`、`SettingsGroup`、`SettingsItem`、`GlassSwitch`、`GridGlassButton` |
| `ui/settings/SettingsScreen.kt` | 808 | `SettingsScreen` |
| `ui/settings/SettingsSections.kt` | 888 | `AppearanceSection`、`AboutSection`、`MiscSection`、`DataSection` |
| `ui/settings/SettingsWidgets.kt` | 493 | `openUrl`、`AboutLink`、`ExportOpt`、`ioScope`、`InfoTile`、`StatInline`、`SettingRow`、`androidxClip` … |
| `ui/settings/SyncConfigDialog.kt` | 191 | `SyncConfigDialog`、`ReadOnlyRow` |
| `ui/share/ShareCardDialog.kt` | 546 | `ShareCardDialog`、`CardMetric`、`renderCardToFile`、`renderCardBitmap`、`probeFont`、`drawShareRow`、`moodText`、`weatherText` … |
| `ui/theme/Design.kt` | 178 |  |
| `ui/theme/Theme.kt` | 278 | `AppTextScale`、`HikingTheme` |

**合计 71 个文件、25948 行**
