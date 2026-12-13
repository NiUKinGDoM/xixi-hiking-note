# 原生版（Android）· 构建说明

> 2026-11-02 从 `2026-08-07-13-58-04/hiking-native` 移出，独立存放，避免和网页版混淆。
> 最后更新：2026-12-11（v1.1.3.8 / versionCode 163）。

## 一、位置

- 工程：`C:\Users\NIU-XC\Desktop\buddy\hiking-native-20261102`
- JDK：`C:\Users\NIU-XC\Desktop\buddy\2026-08-07-13-58-04\jdk-21.0.12`
- Gradle：`C:\Users\NIU-XC\Desktop\buddy\2026-08-07-13-58-04\gradle-9.9.3`
  （**Windows 必须执行 `bin/gradle.bat`**；`release.py` 会自动按平台补扩展名）
- Android SDK：`2026-08-07-13-58-04\android-sdk`（`local.properties` 里是绝对路径，移动后仍然有效）
- 包名：`com.xixi.hiking.nativeapp`（正式版；测试版另有 `.test` 后缀，可同时安装）

## 二、构建命令（复制即用）

```bash
cd "C:/Users/NIU-XC/Desktop/buddy/hiking-native-20261102"
export JAVA_HOME="C:/Users/NIU-XC/Desktop/buddy/2026-08-07-13-58-04/jdk-21.0.12"
export GRADLE="C:/Users/NIU-XC/Desktop/buddy/2026-08-07-13-58-04/gradle-9.9.3/bin/gradle"

"$GRADLE" :app:compileDebugKotlin --console=plain        # 只编译
"$GRADLE" :app:testDebugUnitTest --console=plain          # 147 项测试（13 类）
"$GRADLE" :app:assembleRelease --console=plain            # 出包（R8 混淆 + 资源瘦身）
bash tools/gate.sh                                        # 发版前完整门禁
python tools/release.py --note "这次改了什么"             # 升版本 + 门禁 + 出包 + 发版
```

产物：`app/build/outputs/apk/release/app-release.apk`
→ 打包后**必须复制一份到桌面**（用户长期要求；`release.py` 默认不拷，需要 `--desktop` 或手动拷）。

## 三、工具链（2026-12-07 已全部升级，别再按旧笔记操作）

| 项 | 版本 |
|---|---|
| AGP | 9.5.3（**不能**再 apply `org.jetbrains.kotlin.android` 插件） |
| Gradle | 9.9.3 |
| Kotlin | 2.4.21（AGP 9 内置） |
| KSP | 2.3.15（2.3 起独立版本号） |
| Compose BOM | 2026.12.00（Compose 1.13.1） |
| compileSdk | 37 + `compileSdkMinor = 2`（backdrop 2.0.2 的 AAR 要求 37.2） |
| 液态玻璃库 | `io.github.kyant0:backdrop` 2.0.2 |

AGP 9 移除了 `android.kotlinOptions` → 改用 `kotlin { compilerOptions { jvmTarget } }`。
Compose 1.13 的 lint 不允许 composable 里读 `Locale.getDefault()` → 走 `ui/AppLocale.kt` 的 `appLocale()`。

## 四、视觉基线

`UiSnapshotTest` 共 43 张截图，降采样到 360 宽存 `app/src/test/resources/ui-baseline/`，
逐像素比对（容差 ±10，允许 0.6% 不一致）。**基线 PNG 必须提交进 git**。

有意的 UI 改动才刷基线：

```bash
"$GRADLE" testDebugUnitTest -DupdateBaseline=true --tests "*UiSnapshotTest*" --console=plain
```

- 不要加 `--rerun-tasks`（全量重编会卡死）。
- 强杀 gradle 会留 `test-results/testDebugUnitTest/binary/in-progress-*.bin`，先删干净再跑。
- 临时目录副本的基线常与主工程对不上（渲染环境差异），属已知痛点。

## 五、注意

- 旧构建脚本里的旧版 gradle 相对路径**已失效**，必须用上面的绝对路径。
- 工程有 git，`origin/main` 是正式版；改大文件前可看 `git status` 确认没混进测试版改动。
- `tools/docfresh.py` 会校验 README 版本行 / 版本对照表 / 内置更新日志首条 / 测试项数的一致性，
  改版本号只改 `app/build.gradle.kts` 的 `val vc = N` 一行，其余发版脚本会自动同步。
- 更多流程细节（发版链路、踩坑、通知/闹钟实现）见 `docs/PIPELINE.md`。
