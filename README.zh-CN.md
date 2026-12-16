<div align="center">

<img src="docs/logo.png" alt="born-days-widget logo" width="84" />

# 成长小组件 · born-days-widget

**温馨治愈风格的 Android 出生天数与纪念日桌面小组件**

[![版本](https://img.shields.io/badge/version-1.0.8-E0835A?style=flat-square&labelColor=0F172A)](app/build.gradle.kts)
[![GitHub Stars](https://img.shields.io/github/stars/lfzl000/born-days-widget?style=flat-square&color=FACC15&labelColor=0F172A)](https://github.com/lfzl000/born-days-widget/stargazers)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-22C55E?style=flat-square&logo=android&logoColor=white&labelColor=0F172A)](#快速开始)
[![Kotlin 2.0](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white&labelColor=0F172A)](#本地开发)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-38BDF8?style=flat-square&logo=jetpackcompose&logoColor=white&labelColor=0F172A)](#核心特性)
[![MIT 协议](https://img.shields.io/badge/license-MIT-22C55E?style=flat-square&labelColor=0F172A)](LICENSE)

[English](README.md) · 简体中文 · [核心特性](#核心特性) · [内置主题](#内置主题预览) · [快速开始](#快速开始) · [使用与配置](#使用与配置) · [刷新保障与隐私](#自动刷新保障与隐私) · [本地开发](#本地开发)

</div>

<br />

**`成长小组件`（`born-days-widget`）** 是一款基于 **Kotlin + Jetpack Compose + 原生 AppWidget（`RemoteViews`）** 开发的温馨治愈风 Android 桌面小组件应用。支持记录宝宝、家人或宠物的出生天数，自由设置名字、圆形头像、**阳历 / 农历生日**、20 套内置治愈插画背景（或相册自定义照片）、`1×1`～`2×2` 自适应排版，以及可自定义时间点的每日自动刷新——全程完全离线，无联网权限、无广告、无追踪。

| 自适应多尺寸（最大 `2×2`） | 阳历 / 农历双历法生日 | 20 套治愈背景 + 相册自定义 | 自定义每日自动刷新 |
| :---: | :---: | :---: | :---: |
| **`1×1` / `2×1` / `1×2` / `2×2`**<br><sub>自动缩字防截断 · 支持多组件独立配置</sub> | **1900–2100 天文农历历表**<br><sub>三列农历选择器 · 闰月与大小月兜底</sub> | **模糊、遮罩与柔光头像**<br><sub>相册选图自动修正 EXIF 方向</sub> | **默认 `00:00` 或任意时间**<br><sub>穿透休眠闹钟 + 兜底补刷巡检</sub> |

---

## 核心特性

### 1. 出生天数计算与阳历 / 农历生日
- **贴合习惯的天数规则**：默认按**出生当天算第 1 天**计算（符合宝宝成长与纪念日习惯），每个小组件也可单独切换为整天差值算法。
- **完整支持阳历与农历生日**：内置纯 Kotlin 实现的 1900–2100 年天文农历历表（`ChineseLunarCalendar`），编辑页支持阳历/农历一键无损互转，提供专属三列农历日期选择器（自动识别该年闰月及 29/30 天大小月）。
- **丰富的成长副标题**：支持展示 `X岁X个月` / `X个月X天` 与 `距生日XX天`（或 `今天生日快乐`），选择未来日期时自动切换为预产期倒计时。

### 2. 自定义圆形头像与背景质感微调
- **圆形头像交互编辑与尺寸调节**：通过系统相册选择器选图后自动进入圆形取景编辑器，支持**双指/滑块缩放（`1.0×～4.0×`）与单指拖动位置**（无损保存，随时可二次微调），并支持选择 **偏小 / 标准 / 偏大** 三档头像显示大小；未选图时提供可爱小熊矢量头像，也可一键隐藏。
- **20 套内置治愈插画 + 列表式选择 + 相册选图**：内置 20 套统一水彩绘本风背景（16 款浅色 + 4 款夜色），支持列表样式浏览、浅色/夜色快速筛选及自动匹配推荐文字颜色；也支持从相册导入任意照片。
- **文字清晰度全方位调节**：提供 10 种暖色系文字颜色、**暗色 / 柔白背景遮罩浓度（0%～70%）**、纯 Kotlin **StackBlur 背景模糊（0～25）** 以及 **中心柔光护眼底衬**，换任何复杂照片都能清晰可读。

### 3. 最大 `2×2` 自适应布局与多组件独立管理
- **4 套专属响应式布局**：在桌面拖动边框可在 `1×1`、`2×1`、`1×2`、`2×2` 间自由切换（上限限制为 `2×2`），编辑页顶部支持 4 种尺寸所见即所得实时预览。
- **自适应字号防截断**：结合 Android `autoSizeTextType="uniform"` 与大数字动态字号，顶部农历日期、底部里程碑胶囊及上万天（5 位数）均完整显示不省略。
- **多组件互不干扰**：桌面可同时添加多个不同人物的小组件，轻点桌面上的任意小组件即可直达对应编辑页修改。

### 4. 可自定义每日自动刷新时间
- **自由设定刷新时刻**：默认每天 `00:00` 自动刷新，首页提供 24 小时制时间选择器与快捷预设（`00:00`、`06:30`、`07:30`、`08:00`），可设为起床前或任意分钟即时验证。
- **四层防休眠刷新保障**：融合 `AlarmManager` 穿透休眠唤醒、兜底补刷闹钟、`WorkManager` 定时巡检与首页一键权限自检卡（忽略电池优化 + 精确闹钟）。

---

## 内置主题预览

全部 20 套内置背景均采用「四周点缀、中心留白」构图，保证文字与头像在不同尺寸下都清爽易读：

| 奶油云朵 | 星月晚安 | 蜜桃彩虹 | 薄荷晴空 |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_cream_clouds.jpg" width="150" alt="奶油云朵" /> | <img src="app/src/main/res/drawable-nodpi/bg_starry_moon.jpg" width="150" alt="星月晚安" /> | <img src="app/src/main/res/drawable-nodpi/bg_peach_rainbow.jpg" width="150" alt="蜜桃彩虹" /> | <img src="app/src/main/res/drawable-nodpi/bg_mint_breeze.jpg" width="150" alt="薄荷晴空" /> |

| 暖阳蜂蜜 | 樱花牛奶 | 薰衣草梦 | 晚霞橘光 |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_honey_sunshine.jpg" width="150" alt="暖阳蜂蜜" /> | <img src="app/src/main/res/drawable-nodpi/bg_sakura_milk.jpg" width="150" alt="樱花牛奶" /> | <img src="app/src/main/res/drawable-nodpi/bg_lavender_dream.jpg" width="150" alt="薰衣草梦" /> | <img src="app/src/main/res/drawable-nodpi/bg_sunset_glow.jpg" width="150" alt="晚霞橘光" /> |

| 极光星夜 | 海盐微风 | 暖秋奶油 | 初雪暖冬 |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_aurora_night.jpg" width="150" alt="极光星夜" /> | <img src="app/src/main/res/drawable-nodpi/bg_ocean_breeze.jpg" width="150" alt="海盐微风" /> | <img src="app/src/main/res/drawable-nodpi/bg_autumn_cream.jpg" width="150" alt="暖秋奶油" /> | <img src="app/src/main/res/drawable-nodpi/bg_snowy_winter.jpg" width="150" alt="初雪暖冬" /> |

| 草莓奶昔 | 晨露森语 | 热气球梦 | 棉花糖云 |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_strawberry_cream.jpg" width="150" alt="草莓奶昔" /> | <img src="app/src/main/res/drawable-nodpi/bg_eucalyptus_morning.jpg" width="150" alt="晨露森语" /> | <img src="app/src/main/res/drawable-nodpi/bg_hot_air_balloon.jpg" width="150" alt="热气球梦" /> | <img src="app/src/main/res/drawable-nodpi/bg_cotton_candy_dusk.jpg" width="150" alt="棉花糖云" /> |

| 青柠气泡 | 鲸鱼梦海 | 抹茶清风 | 萤火仲夏 |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_lemon_soda.jpg" width="150" alt="青柠气泡" /> | <img src="app/src/main/res/drawable-nodpi/bg_whale_lullaby.jpg" width="150" alt="鲸鱼梦海" /> | <img src="app/src/main/res/drawable-nodpi/bg_matcha_garden.jpg" width="150" alt="抹茶清风" /> | <img src="app/src/main/res/drawable-nodpi/bg_midnight_fireflies.jpg" width="150" alt="萤火仲夏" /> |

---

## 快速开始

**环境要求：** JDK 17、Android SDK（`compileSdk = 35`，`minSdk = 26`）及 Android 8.0+ 手机。

### 1. 拉取代码、运行测试与构建

```bash
git clone https://github.com/lfzl000/born-days-widget.git
cd born-days-widget

# 如未设置 ANDROID_HOME，配置本机 Android SDK 路径
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties

# 运行单元测试并构建 Debug APK
./gradlew testDebugUnitTest assembleDebug
```

### 2. 通过 ADB 安装到手机

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

> [!TIP]
> 你可以先在 App 首页点击「先定制名字 / 头像 / 背景样式」保存默认预设；之后从手机桌面小组件列表拖出「暖光成长天数」时，会自动带入刚刚配好的内容。

---

## 使用与配置

### 四种自适应尺寸说明

| 尺寸 | 排版风格 | 展示内容 |
| :---: | --- | --- |
| **`1×1`** | 迷你方形卡片 | 圆形头像 + 粗体天数 + 名字 |
| **`2×1`** | 横向宽条卡片 | 左侧圆形头像 + 右侧名字、天数与简洁岁数副标题 |
| **`1×2`** | 竖向高卡片 | 居中头像 + 名字 + 大号天数 + 底部里程碑胶囊 |
| **`2×2`** | 完整展示卡片 | 顶部头像/名字/出生日期（阳历或农历）+ 居中大号天数 + 底部年龄与距生日胶囊 |

### 阳历与农历生日规则

| 历法 | 选择器与卡片日期 | 下次生日倒计时规则 |
| --- | --- | --- |
| **阳历（公历）** | Material 3 公历选择器（`2025.08.20 出生`） | 按每年同月同日计算；2 月 29 日出生在非闰年自动按 2 月 28 日计算。 |
| **农历（阴历）** | 三列农历选择器，动态展示闰月与大小月（`农历2025年闰六月廿七`） | 按每年农历同月同日换算公历；出生在闰月且目标年无该闰月时回退至对应正历月，出生在三十且目标月仅 29 天时自动取廿九。 |

### Release 正式版签名打包（`keystore.properties`）

在项目根目录创建 `keystore.properties`（已在 `.gitignore` 中排除，不会上传到仓库）：

```properties
storeFile=keystore/release.jks
storePassword=你的keystore密码
keyAlias=borndays
keyPassword=你的key密码
```

执行以下命令即可构建启用 R8 代码与资源瘦身的正式版 APK（约 2.9 MB）：

```bash
./gradlew assembleRelease
# 产物路径：app/build/outputs/apk/release/app-release.apk
```

> [!NOTE]
> 请勿将 `keystore.properties`、`*.jks` 或 `*.keystore` 提交至 Git，同时务必妥善备份正式签名文件——后续覆盖升级必须使用同一签名，否则无法保留已有小组件数据。

---

## 自动刷新保障与隐私

- **100% 离线运行、零联网权限**：Manifest 不申请 `INTERNET` 权限，所有日期配置与裁剪后的图片均保存在应用私有目录（`SharedPreferences` 与 `filesDir/widget_images/`）。
- **免存储权限导入照片**：通过系统 `PickVisualMedia` 选图并复制缩放、修正 EXIF 方向至私有目录，原图移动或相册临时授权过期也不会导致小组件图裂。
- **自动清理冗余文件**：从桌面移除小组件时，自动清理其配置与不再被引用的私有图片文件。
- **国产系统夜间休眠适配**：首页内置「每日自动刷新保障」自检卡，一键引导开启「允许后台不休眠」与「精确闹钟」权限。

<details>
<summary><strong>四层每日自动刷新机制的工作原理</strong></summary>

1. **主定时唤醒闹钟（`AlarmManager`）**：按用户设定的 `HH:mm:03`（默认 `00:00:03`）注册 `RTC_WAKEUP` 闹钟；已获精确闹钟权限时使用 `setExactAndAllowWhileIdle`，否则自动降级为免权限的 `setAndAllowWhileIdle` 穿透 Doze 休眠。
2. **兜底补刷闹钟**：夜间/零点档自动附加 `07:05` 晨间补刷闹钟，白天档在主时间 `+30 分钟` 处设兜底闹钟；若当天已刷新过则零开销跳过。
3. **WorkManager 双重冗余**：同时维护单次定时 `MidnightUpdateWorker` 与每 2 小时运行的 `PeriodicCatchupWorker`（仅在日期变化时重绘）。
4. **系统事件接管与异步渲染**：监听 `BOOT_COMPLETED`、`TIME_SET`、`TIMEZONE_CHANGED`、`MY_PACKAGE_REPLACED` 及精确闹钟权限变更广播，使用 `goAsync()` 异步完成位图绘制，避免被系统提前回收。

</details>

<details>
<summary><strong>为何采用混合 RemoteViews + 受控分辨率位图渲染</strong></summary>

- Android `AppWidgetManager.updateAppWidget` 通过 Binder IPC 传输 `RemoteViews`（单次上限约 1 MB）。`WidgetBitmapRenderer` 按 4 种尺寸分别渲染精确裁切的圆角背景位图（`200×200` 至 `340×340`）、纯 Kotlin StackBlur 与遮罩，再叠加 `96×96` / `128×128` 圆形头像，将单次 IPC 体积稳定控制在 530 KB 以内，同时保持上层原生文字在 Android 8～16 上始终锐利清晰。

</details>

---

## 本地开发

### 目录结构

```text
born-days-widget/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── docs/logo.png                             # 文档展示用圆角图标
└── app/
    ├── build.gradle.kts                      # AGP 8.7 / Kotlin 2.0 / Compose / Release 签名配置
    ├── proguard-rules.pro                    # AppWidget 与 Worker 的 R8 混淆保留规则
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml           # Activity、WidgetProvider 与广播声明
        │   ├── java/com/borndays/widget/
        │   │   ├── BornDaysApp.kt            # Application 入口与调度器初始化
        │   │   ├── model/WidgetModels.kt     # 配置模型、20 套内置背景、10 种文字配色与尺寸枚举
        │   │   ├── domain/
        │   │   │   ├── BirthDateCalculator.kt    # 出生天数、岁数月龄与生日倒计时计算
        │   │   │   └── ChineseLunarCalendar.kt   # 纯 Kotlin 1900–2100 农历历法引擎
        │   │   ├── data/WidgetStorage.kt         # 按组件 ID 持久化存储与 EXIF 安全导图
        │   │   ├── widget/
        │   │   │   ├── BornDaysWidgetProvider.kt # 响应式 AppWidgetProvider 与 goAsync 刷新
        │   │   │   ├── WidgetBitmapRenderer.kt   # 居中裁切、StackBlur、遮罩与柔光头像渲染
        │   │   │   ├── WidgetRefreshScheduler.kt # AlarmManager + WorkManager 统一调度器
        │   │   │   └── MidnightUpdateWorker.kt   # 每日定时与 2 小时兜底巡检 Worker
        │   │   └── ui/
        │   │       ├── MainActivity.kt           # 首页管理面板、刷新保障卡与时间选择器
        │   │       ├── WidgetConfigActivity.kt   # 所见即所得小组件编辑页
        │   │       ├── components/
        │   │       │   ├── WidgetLivePreview.kt  # 1×1 / 2×1 / 1×2 / 2×2 实时预览组件
        │   │       │   └── LunarDatePickerDialog.kt # 三列农历日期选择弹窗
        │   │       └── theme/WarmTheme.kt        # 奶油暖色系 Material 3 主题
        │   └── res/
        │       ├── drawable-nodpi/           # 20 套内置水彩背景与自适应图标素材
        │       ├── layout/                   # 1×1、2×1、1×2、2×2 及预览布局 XML
        │       └── xml/born_days_widget_info.xml # 小组件尺寸范围（最小 1×1，最大 2×2）声明
        └── test/java/com/borndays/widget/
            └── BirthDateCalculatorTest.kt    # JVM 单元测试（阳历/农历、闰月、定时调度）
```

### 常用开发命令

```bash
./gradlew testDebugUnitTest   # 运行纯 JVM 单元测试（天数计算、农历转换、定时调度）
./gradlew assembleDebug       # 构建 Debug 安装包
./gradlew assembleRelease     # 构建 R8 瘦身并签名的 Release 安装包
```

---

## 开源协议

[MIT](LICENSE)
