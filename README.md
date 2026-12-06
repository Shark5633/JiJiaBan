# 记加班（JiaBanJi）

一款原生 Android「记加班」小工具：日历记账 + 统计看板，界面走极简、卡片式、毛玻璃拟态风格，所有数据只存在手机本地（Room / SQLite），不联网、不上传。

## 下载安装

- **APK**：打开仓库 **Releases** → `记加班 APK（自动构建）` → 下载 `JiaBanJi-1.1-debug.apk`。
  该包由 GitHub Actions 在每次 main 分支更新后自动编译，使用 debug 签名，可直接安装；与本地 release 签名包不能互相覆盖，切换前请先卸载旧版本。
- 也可用 Android Studio 打开本工程自行编译（见「构建与运行」）。
- 卸载会清除本地数据，换包前请先在「统计 → 数据备份」里导出 CSV。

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
- `type`：`白班` / `早班` / `中班` / `晚班` / `休息` / `请假`（也接受 `DAY` / `EARLY` / `MID` / `NIGHT` / `REST` / `LEAVE` 或 0–5；旧版本的 `工作日` / `周末` / `节假日` 仍可读入，分别落到白班 / 休息 / 休息）。
- `workHours`：上班工时，默认 8；休息 / 请假写 0。
- `overtimeHours`：加班时长，可带小数（如 `1.5`），没有就写 0。
- `note`：备注，含逗号或引号时用双引号包裹即可。
- 导出文件带 UTF-8 BOM，Excel 直接双击打开中文不乱码；损坏或不合法行在导入时会被自动跳过。
- 导入为**按日期覆盖**：同一天的老记录会被 CSV 里的新值替换，其他日期不受影响。
- **兼容旧备份**：`date,hours,type,note` 四列的老文件（含更早的「工作日 / 周末 / 节假日」类型）可直接导入，`hours` 记为加班时长，上班工时按班次取默认值（上班 8h、休息 / 请假 0h）。

## 目录结构

```
app/src/main/java/com/jijiaban/overtime/
├─ MainActivity.kt            # 单 Activity，edge-to-edge，浅色状态栏
├─ data/
│  ├─ OvertimeRecord.kt       # 实体（date=epochDay 唯一索引）+ 班次枚举（ShiftType）
│  ├─ RecordDao.kt            # observeAll / 单条与批量 upsert / deleteByDate
│  ├─ AppDatabase.kt          # Room 数据库（version 2，含 1→2 迁移）
│  ├─ RecordRepository.kt     # 写入 / 删除 / 快照 / 批量导入
│  ├─ CsvCodec.kt             # CSV 编解码（v2 五列 + v1 四列兼容）
│  └─ CsvFile.kt              # 通过 SAF uri 读写文本
└─ ui/
   ├─ App.kt                  # 骨架、毛玻璃底部页签、CSV 导入导出入口
   ├─ CalendarScreen.kt       # 日历页（汇总卡 + 月网格 + 本月明细）
   ├─ StatsScreen.kt          # 统计页（含数据备份卡片）
   ├─ RecordEditorSheet.kt    # 底部编辑弹层（班次 + 上班工时 + 加班时长）
   ├─ OvertimeUi.kt           # 数值 / 周几格式化、班次配色
   ├─ theme/Theme.kt          # 极浅三色渐变背景 + Accent #5B6CF9
   └─ components/Glass.kt     # glass() 毛玻璃、AuroraBackground、圆形/胶囊玻璃按钮
```

## 构建与运行

环境要求：JDK 17+（Android Studio 自带 JBR 即可）、Android SDK（platform 36）。

用 Android Studio 打开本目录即可（IDE 会自动补齐 `local.properties` 与 Gradle wrapper）。若要命令行构建，先补 wrapper：

```powershell
# 仓库未包含 gradle-wrapper.jar（二进制文件），需要先生成
gradle wrapper --gradle-version 8.13
```

构建：

```powershell
$env:JAVA_HOME='D:\Android\Android Studio\jbr'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"

.\gradlew.bat :app:assembleDebug   --console=plain   # 调试包
.\gradlew.bat :app:assembleRelease --console=plain   # release 包（需自备 keystore.properties，否则不签名）
```

产物：

- `app\build\outputs\apk\debug\app-debug.apk`
- `app\build\outputs\apk\release\app-release.apk`

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## 自动构建

`.github/workflows/build-apk.yml`：每次推送到 `main` 或手动触发时，用 JDK 17 + Gradle 8.13 编译 debug APK，并发布到固定标签 `apk-latest` 的 Release，供随时下载。

## 签名

本地 release 包使用自建 keystore，口令与文件均不入库（`keystore.properties` 已 gitignore）。自行发布时：

1. 生成 keystore：`keytool -genkeypair -v -keystore jijiaban-release.jks -alias jijiaban -keyalg RSA -keysize 2048 -validity 36500`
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
- 数据库版本 2：从 1 升级时自动 `ALTER TABLE ... ADD COLUMN workHours`，老记录的 `hours` 转为加班时长，上班工时补 8（休息 / 请假补 0），不需要重装或清数据。
- 统计口径：累计加班 = 所有记录的加班时长之和（休息日加班也算）；上班工时合计只累加上班班次；出勤天数 = 白 / 早 / 中 / 晚的天数；休息、请假只计天数。
- 换机迁移：旧机「导出 CSV」→ 传到新机（微信/网盘/数据线都行）→ 新机「导入 CSV」。

## 已知限制

- 班次靠手选，未对接排班表 / 考勤系统自动导入。
- 一天只能记一个班次；跨天连班需要拆成两天记。
- 仅手机竖屏适配，未做平板 / 横屏布局。
- debug 与 release 签名不同，二者不能互相覆盖安装（先卸载旧包再装另一种）。
- 仓库未包含 `gradle-wrapper.jar`（二进制），首次命令行构建需先执行 `gradle wrapper`。
