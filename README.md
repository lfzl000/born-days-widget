# 成长小组件（BornDaysWidget）

一款温馨治愈风格的 Android 桌面出生天数小组件应用，使用 Kotlin + Jetpack Compose + 原生 AppWidget（RemoteViews）开发。

## 主要功能

- **出生天数与年龄展示**：支持自定义名字与出生日期，默认按「出生当天算第 1 天」计算（可切换），支持显示「X岁X个月」与「距下次生日还有 X 天」。
- **阳历 / 农历生日双历法**：内置 1900–2100 年农历天文历表，支持公历/农历双向互转、三列农历选择器（自动识别闰月与大小月）、农历生日倒计时与闰月/三十自动兜底。
- **自定义头像**：支持从系统相册选取头像（自动修正 EXIF 方向并裁圆加柔光描边），也提供默认可爱小熊头像与隐藏开关。
- **12 套内置治愈背景 + 相册自定义**：内置 12 套温馨水彩/柔光背景，支持从相册导入自定义背景图，并可调节 10 种文字颜色、暗色/柔白遮罩浓度、背景模糊度及中心柔光护眼底衬。
- **自适应多尺寸（最大 2×2）**：支持在桌面自由缩放为 `1×1`、`2×1`、`1×2`、`2×2` 四种专属布局，支持桌面添加多个独立小组件，轻点小组件即可直达对应编辑页。
- **可自定义每日自动刷新时间**：默认 `00:00`，支持自定义任意刷新时间点；结合 `AlarmManager`（`setExactAndAllowWhileIdle` / `setAndAllowWhileIdle`）、兜底补刷闹钟与 `WorkManager` 定时巡检，并在首页提供忽略电池优化与精确闹钟一键引导。

## 构建说明

### 1. 环境要求
- JDK 17
- Android SDK（`compileSdk = 35`，`minSdk = 26`）

### 2. 运行单元测试与 Debug 构建
```bash
./gradlew testDebugUnitTest assembleDebug
```

### 3. Release 签名打包
在项目根目录创建 `keystore.properties`（已被 `.gitignore` 忽略，切勿提交到仓库）：
```properties
storeFile=keystore/release.jks
storePassword=你的keystore密码
keyAlias=borndays
keyPassword=你的key密码
```
然后执行：
```bash
./gradlew assembleRelease
```
产物路径：`app/build/outputs/apk/release/app-release.apk`
