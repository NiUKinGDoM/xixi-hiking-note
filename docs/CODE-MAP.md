# 代码地图（自动生成，勿手改）

`python tools/map.py` 重新生成；`python tools/map.py --check` 校验是否过期。

| 文件 | 行数 | 主要声明 |
|---|---|---|
| `MainActivity.kt` | 1484 | `androidx`、`AppRoot`、`PlaceholderScreen`、`sampleRecords`、`samplePlans` |
| `data/ApkDownloader.kt` | 363 |  |
| `data/BackupExport.kt` | 261 |  |
| `data/BackupParser.kt` | 384 | `parseWebDav`、`readDavConfig`、`normalizeDavUrl`、`decPwd` |
| `data/ContextExt.kt` | 21 | `Context` |
| `data/CrashGuard.kt` | 255 |  |
| `data/Daos.kt` | 191 | `buildDatabase` |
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
| `ui/AppChrome.kt` | 1091 | `pillScale`、`TabsItems`、`GlassBottomBar`、`featherAlpha`、`featherBrush`、`TopGlassBar`、`FpsPill`、`rememberFps` … |
| `ui/AppLocale.kt` | 30 | `appLocale` |
| `ui/Aurora.kt` | 205 | `AuroraLayer`、`Spot`、`seg`、`smooth` |
| `ui/Confetti.kt` | 115 | `ConfettiOverlay` |
| `ui/Glass.kt` | 112 | `glassPanel` |
| `ui/GlassOverlay.kt` | 768 | `GlassOverlay`、`GlassOverlayImpl`、`OverlayBody` |
| `ui/GlassPickers.kt` | 548 | `GlassDateTimePicker`、`StepArrow`、`RepeatButton`、`Stepper`、`MoodWeatherPicker`、`PickerField`、`parseToCalendar`、`emojiOf` |
| `ui/GlassWidgets.kt` | 400 | `GlassTextField`、`GlassButton`、`GlassConfirm`、`GlassSegmented`、`FieldLabel`、`DialogTitle`、`DialogMessage`、`DialogCloseBar` |
| `ui/GlobalSearchBar.kt` | 119 | `GlobalSearchBar` |
| `ui/LegalConsent.kt` | 293 | `LegalConsentScreen`、`LegalLinkLine`、`buildCheckText`、`buildStateTitle` |
| `ui/PageFab.kt` | 79 | `RegisterPageFab` |
| `ui/SafeTap.kt` | 147 | `safeClickable`、`safeCombinedClickable` |
| `ui/Toast.kt` | 188 | `AppToastHost` |
| `ui/liquid/GlassChipFace.kt` | 125 | `DrawScope` |
| `ui/liquid/GlassPressSweep.kt` | 79 | `rememberPressSweep` |
| `ui/liquid/GlassShaders.kt` | 121 |  |
| `ui/liquid/LiquidGlass.kt` | 1415 | `LiquidBackdropHost`、`liquidGlassSurface`、`glassBar`、`LocalDark`、`glassPill`、`androidx`、`glassStatic`、`staticGlassSurface` … |
| `ui/milestones/MilestoneListDialog.kt` | 267 | `MilestoneListDialog`、`MilestoneRow`、`MilestoneEntryCard` |
| `ui/overview/HeatmapView.kt` | 448 | `HeatmapCard`、`DayRecordRow`、`PickChip`、`fmt1`、`fmtDuration` |
| `ui/overview/OverviewScreen.kt` | 1044 | `OverviewScreen`、`YMChip`、`GuideLine`、`findTimeMachine`、`StatCard`、`fmtH`、`MiniStat`、`SoftErrChip` |
| `ui/overview/YearReviewDialog.kt` | 485 | `yearRecordsOf`、`ymd`、`calcYearStats`、`YearReviewDialog`、`MetricCard`、`durNum`、`durUnit`、`pctChange` … |
| `ui/overview/YearReviewImage.kt` | 183 |  |
| `ui/photos/PhotoLightbox.kt` | 616 | `PhotoLightbox`、`ZoomableImage`、`CircleButton`、`LightboxPill`、`shareOne`、`saveToGallery` |
| `ui/photos/Photos.kt` | 149 | `PhotoThumb`、`PhotoStrip`、`PhotoPickerGrid` |
| `ui/plans/PlanCalendarView.kt` | 459 | `PlanCalendarView`、`DayDetailHeader`、`PlanDetailRow`、`EmptyHint`、`cnDate`、`relBadge` |
| `ui/plans/PlanDetailDialog.kt` | 440 | `PlanDetailDialog`、`normalizePlanDate`、`displayPlanDate`、`PlanDueDialog` |
| `ui/plans/PlansScreen.kt` | 1021 | `PlansScreen`、`PlansGuideCard`、`PlanRow`、`SortArrow`、`PlanBadge`、`RowIconAction`、`daysBetween`、`RoundIconButton` … |
| `ui/records/MountainBookView.kt` | 838 | `ridgeOf`、`MountainBookView`、`MtnCard`、`MtnDrawer`、`DrawerPill`、`MtnMergeDialog`、`StatCell`、`diffNameOnly` … |
| `ui/records/RecordDetailDialog.kt` | 368 | `RecordDetailDialog`、`Pill`、`fmt1`、`fmtDur` |
| `ui/records/RecordEditDialog.kt` | 508 | `diffLabel`、`normalizeDateInput`、`RecordEditDialog`、`displayDateTime`、`exifDateTime` |
| `ui/records/RecordListScreen.kt` | 945 | `RecordListScreen`、`RecordRow`、`RoundIconButton`、`RecordsGuideCard`、`SmallPill`、`PagerButton`、`SortHeader` |
| `ui/settings/AboutDialogs.kt` | 938 | `Clause`、`LegalClauseCard`、`DocDialog`、`PrivacyPolicyDialog`、`DisclaimerDialog`、`ChangelogDialog`、`VersionBlock`、`parseChangelogBody` … |
| `ui/settings/CloudBackupsDialog.kt` | 287 | `CloudBackupsDialog` |
| `ui/settings/FullChangelog.kt` | 820 |  |
| `ui/settings/LocalBackupsDialog.kt` | 317 | `LocalBackupsDialog`、`agoText` |
| `ui/settings/PhotoUsageDialog.kt` | 311 | `PhotoUsageDialog`、`sizeParts` |
| `ui/settings/SettingsComponents.kt` | 412 | `indigoColor`、`SettingsGroup`、`SettingsItem`、`GlassSwitch`、`GridGlassButton` |
| `ui/settings/SettingsScreen.kt` | 807 | `SettingsScreen` |
| `ui/settings/SettingsSections.kt` | 887 | `AppearanceSection`、`AboutSection`、`MiscSection`、`DataSection` |
| `ui/settings/SettingsWidgets.kt` | 492 | `openUrl`、`AboutLink`、`ExportOpt`、`ioScope`、`InfoTile`、`StatInline`、`SettingRow`、`androidxClip` … |
| `ui/settings/SyncConfigDialog.kt` | 191 | `SyncConfigDialog`、`ReadOnlyRow` |
| `ui/share/ShareCardDialog.kt` | 546 | `ShareCardDialog`、`CardMetric`、`renderCardToFile`、`renderCardBitmap`、`probeFont`、`drawShareRow`、`moodText`、`weatherText` … |
| `ui/theme/Design.kt` | 130 |  |
| `ui/theme/Theme.kt` | 277 | `AppTextScale`、`HikingTheme` |

**合计 70 个文件、25837 行**
