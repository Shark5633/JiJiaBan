# 记加班 1.1

> 一个只存本机的 Android 加班记录本：日历记账 + 统计看板，极简卡片、毛玻璃拟态，不联网、不上传。版本 **1.1**（versionCode 2）。

## 下载安装

| 方式 | 链接 |
| --- | --- |
| 直接下载 APK（推荐） | [jijiaban-1.1.apk](https://github.com/Shark5633/JiJiaBan/releases/download/apk-latest/jijiaban-1.1.apk) |
| 看所有版本 / 历史包 | [Releases](https://github.com/Shark5633/JiJiaBan/releases) |
| 自己编译 | 克隆仓库，Android Studio 打开（见「构建与运行」） |

APK 由 GitHub Actions 在每次 main 分支更新后自动编译（JDK 17 + Gradle 8.13），文件名 **jijiaban-1.1.apk**（记加班 1.1），版本 1.1 / versionCode 2，约 9.3 MB，**debug 签名**，可直接安装。

- 与本地自签的 release 包签名不同，两者不能互相覆盖；换包前请先卸载旧版。
- 卸载会清除本地数据，换包前请先在「统计 → 数据备份」里导出 CSV。

## 界面预览

<p align="center">
  <img src="https://aka.doubaocdn.com/s/7l4p2WhUCV" width="235" alt="日历页" />
  <img src="https://aka.doubaocdn.com/s/ocGHHWH0nX" width="235" alt="记录编辑层" />
  <img src="https://aka.doubaocdn.com/s/4Nuh6c59Vb" width="235" alt="本月明细" />
</p>

<p align="center">
  <img src="https://aka.doubaocdn.com/s/KUtAispDmm" width="235" alt="统计页" />
</p>

<p align="center"><sub>日历页 → 记录编辑层 → 本月明细 → 统计页（Android 14 / API 36 模拟器，1080×2400）</sub></p>

## 技术栈

| 项目 | 选型 |
| --- | --- |
| 语言 / UI | Kotlin 2.0.21 + Jetpack Compose（Material 3） |
| 构建 | AGP 8.13.0 + Gradle 8.13 |
| 本地存储 | Room 2.6.1（KSP 编译器） |
| SDK | compileSdk / targetSdk 36，minSdk 26 |
| 架构 | 单 Activity + Compose 状态驱动，DAO → Repository → Flow → Screen |

## 功能

- **日历**：整月网格，每天一条记录；点任意日期弹出底部编辑层。
  - 班次分 **白班 / 早班 / 中班 / 晚班 / 休息 / 请假** 六种，每种一个代表色：蓝 / 橙 / 绿 / 紫 / 灰 / 珊瑚。
  - 每条记录同时保存两项时间：**上班工时**（默认 8 小时，可点 4/6/8/10/12 快捷值或 ±0.5 步进自选）与 **加班时长**（默认 0，快捷 0/1/2/3/4/6，最多 16）。
  - 休息 / 请假不填上班工时，只标状态；但休息日真被叫去加班时，加班时长照样能记。
  - 可加备注；已有记录的日期显示「更新记录 + 删除这条记录」。
  - **本月明细**：每行左侧日期块用班次实色，班次胶囊前带同色圆点，右侧「加班 Xh」在上、「上班 Xh」在下，一眼分清班次与两种时长。
- **统计**：本月 / 本年切换，累计加班、上班工时合计、出勤天数、日均加班、最长单日，近 6 个月加班柱状趋势，六种班次的天数分布，以及休息 / 请假天数汇总。
- **数据备份**：统计页底部「导出 CSV / 导入 CSV」，走系统文件选择器（SAF），不需要存储权限。
- 月份左右翻页，非当月时顶部出现「回到本月」胶囊。
- 全部数据落 `jijiaban.db`，冷启动、覆盖升级后均保留（1 → 2 版本带数据库迁移）。

## CSV 备份格式

```
date,type,workHours,overtimeHours,note
2026-12-03,晚班,12,3,夜班补贴
2026-12-05,休息,0,4,"周六, 被叫去加班"
2026-12-08,请假,0,0,调休一天
```

- `date`：`yyyy-MM-dd`，按日期去重，一天一条。
- `type`：`白班` / `早班` / `中班` / `晚班` / `休息` / `请假`（也接受 `DAY` / `EARLY` / `MID` / `NIGHT` / `REST` / `LEAVE` 或 0–5；旧版本的 `工作日` / `周末` / `节假日` 仍可读入）。
- `workHours`：上班工时，默认 8；休息 / 请假写 0。
- `overtimeHours`：加班时长，可带小数（如 `1.5`）。
- `note`：备注，含逗号或引号时用双引号包裹。
- 导出文件带 UTF-8 BOM，Excel 直接双击打开中文不乱码；破坏行导入时自动跳过。
- 导入为**按日期覆盖**：同一天的老记录被新值替换，其他日期不受影响。
- **兼容旧备份**：`date,hours,type,note` 四列的老文件可直接导入，`hours` 记为加班时长，上班工时按班次取默认值。

## 目录结构

```
app/src/main/java/com/jijiaban/overtime/
├─ MainActivity.kt            # 单 Activity，edge-to-edge，浅色状态栏
├─ data/
│  ├─ OvertimeRecord.kt       # 实体（date=epochDay 唯一索引）+ 班次枚举
│  ├─ RecordDao.kt            # observeAll / upsert / deleteByDate
│  ├─ AppDatabase.kt          # Room 数据库（version 2，含 1→2 迁移）
│  ├─ RecordRepository.kt     # 写入 / 删除 / 快照 / 批量导入
│  ├─ CsvCodec.kt             # CSV 编解码（v2 五列 + v1 四列兼容）
│  └─ CsvFile.kt              # 通过 SAF uri 读写文本
└─ ui/
   ├─ App.kt                  # 骨架、毛玻璃底部页签、CSV 导入导出
   ├─ CalendarScreen.kt       # 日历页（汇总卡 + 月网格 + 本月明细）
   ├─ StatsScreen.kt          # 统计页（含数据备份卡片）
   ├─ RecordEditorSheet.kt    # 底部编辑弹层（班次 + 上班工时 + 加班时长）
   ├─ OvertimeUi.kt           # 数值 / 周几格式化、班次配色
   ├─ theme/Theme.kt          # 极浅三色渐变背景 + Accent #5B6CF9
   └─ components/Glass.kt     # glass() 毛玻璃、AuroraBackground、玻璃按钮
```

## 构建与运行

环境要求：JDK 17+（Android Studio 自带 JBR 即可）、Android SDK（platform 36）。

用 Android Studio 打开本目录即可（IDE 会自动补齐 `local.properties` 与 Gradle wrapper）。命令行构建先补 wrapper：

```powershell
gradle wrapper --gradle-version 8.13
```

```powershell
$env:JAVA_HOME='D:\Android\Android Studio\jbr'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"

.\gradlew.bat :app:assembleDebug   --console=plain
.\gradlew.bat :app:assembleRelease --console=plain
```

产物在 `app\build\outputs\apk\debug\app-debug.apk` 与 `release\app-release.apk`，安装：

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## 自动构建

`.github/workflows/build-apk.yml`：推送到 `main` 或手动触发时，用 JDK 17 + Gradle 8.13 编译 debug APK，重命名为 `jijiaban-1.1.apk`，清理旧附件后用 `gh release upload` 发布到固定标签 `apk-latest` 的 Release（正式版，会占用 Latest），供随时下载。

## 反馈

有想法请直接开 [Issue](https://github.com/Shark5633/JiJiaBan/issues/new/choose)，里面有现成表单：问你的班制、每天工时、现在记加班最烦的是什么。这比一句“求改进”有用得多，我按真实场景排优先级。

## 签名

本地 release 包使用自建 keystore，口令与文件均不入库（`keystore.properties` 已 gitignore）。自行发布时：

1. `keytool -genkeypair -v -keystore jijiaban-release.jks -alias jijiaban -keyalg RSA -keysize 2048 -validity 36500`
2. 在工程根目录建 `keystore.properties`：

```properties
storeFile=../keystore/jijiaban-release.jks
storePassword=你的口令
keyAlias=jijiaban
keyPassword=你的口令
```

3. `app/build.gradle.kts` 会自动读取并用于 release 签名；文件不存在时 release 不签名，不影响 debug 构建。

## 数据说明

- 表名 `overtime_records`，字段：`id`、`date`（epochDay，唯一索引）、`hours`（加班时长，沿用历史列名）、`workHours`（上班工时，默认 8）、`type`（0 白班 / 1 早班 / 2 中班 / 3 晚班 / 4 休息 / 5 请假）、`note`、`updatedAt`。
- 数据库版本 2：从 1 升级时自动 `ALTER TABLE ... ADD COLUMN workHours`，老记录的 `hours` 转为加班时长，上班工时补 8（休息 / 请假补 0）。
- 统计口径：累计加班 = 所有记录的加班时长之和（休息日加班也算）；上班工时合计只累加上班班次；出勤天数 = 白 / 早 / 中 / 晚的天数。
- 换机迁移：旧机「导出 CSV」→ 传到新机 → 新机「导入 CSV」。

## 已知限制

- 班次靠手选，未对接排班表 / 考勤系统自动导入。
- 一天只能记一个班次；跨天连班需要拆成两天记。
- 仅手机竖屏适配，未做平板 / 横屏布局。
- debug 与 release 签名不同，二者不能互相覆盖安装。
- 仓库未包含 `gradle-wrapper.jar`（二进制），首次命令行构建需先执行 `gradle wrapper`。
