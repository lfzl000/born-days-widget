<div align="center">

<img src="docs/logo.png" alt="born-days-widget logo" width="84" />

# born-days-widget

**Warm Healing Baby & Milestone Days-Lived Home Screen Widget for Android**

[![Version](https://img.shields.io/badge/version-1.0.8-E0835A?style=flat-square&labelColor=0F172A)](app/build.gradle.kts)
[![GitHub Stars](https://img.shields.io/github/stars/lfzl000/born-days-widget?style=flat-square&color=FACC15&labelColor=0F172A)](https://github.com/lfzl000/born-days-widget/stargazers)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-22C55E?style=flat-square&logo=android&logoColor=white&labelColor=0F172A)](#quick-start)
[![Kotlin 2.0](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white&labelColor=0F172A)](#development)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-38BDF8?style=flat-square&logo=jetpackcompose&logoColor=white&labelColor=0F172A)](#core-features)
[![MIT License](https://img.shields.io/badge/license-MIT-22C55E?style=flat-square&labelColor=0F172A)](LICENSE)

English · [简体中文](README.zh-CN.md) · [Core Features](#core-features) · [Built-in Themes](#built-in-themes) · [Quick Start](#quick-start) · [Configuration](#configuration) · [Reliability & Privacy](#reliability--privacy) · [Development](#development)

</div>

<br />

**`born-days-widget`** (**成长小组件**) is a warm, healing-style Android home screen widget built with **Kotlin + Jetpack Compose + native Android AppWidget (`RemoteViews`)**. Track how many days your baby, loved one, or pet has been in the world with custom names, circular avatars, **Solar & Chinese Lunar birthdays**, 20 built-in storybook watercolor backgrounds (or your own photos), adaptive `1×1` to `2×2` layouts, and customizable daily auto-refresh schedules — completely offline with zero ads or tracking.

| Adaptive Layouts (`1×1 ~ 2×2`) | Solar & Chinese Lunar Birthdays | 20 Built-in Themes & Custom Photos | Custom Daily Auto-Refresh |
| :---: | :---: | :---: | :---: |
| **4 Tailored Layouts**<br><sub>Auto-sizing text & multi-widget support</sub> | **1900–2100 Astronomical Table**<br><sub>Leap-month & 29/30-day fallback</sub> | **StackBlur, Scrim & Halo Avatar**<br><sub>EXIF-corrected private photo storage</sub> | **Default `00:00` or Any Time**<br><sub>Doze-safe Alarms + WorkManager net</sub> |

---

## Core Features

### 1. Days-Lived Counter & Solar / Lunar Birthdays
- **Flexible day-count convention**: Defaults to **inclusive Day 1** (born today = Day 1, standard baby/milestone convention), with a per-widget toggle for elapsed-difference counting.
- **Full Solar & Chinese Lunar calendar support**: Built-in pure-Kotlin 1900–2100 astronomical lunar table (`ChineseLunarCalendar`) with a dedicated 3-column lunar picker (auto-detecting leap months and 29/30-day months), two-way live conversion, and accurate lunar birthday countdowns.
- **Rich milestone subtitles**: Displays age breakdown (`X岁X个月` / `X个月X天`) and countdown to next solar or lunar birthday, plus graceful due-date countdowns when a future date is selected.

### 2. Custom Circular Avatars & Visual Tuning
- **Circular halo avatar & interactive cropper**: Pick any photo via Android Photo Picker (no legacy storage permission required) and fine-tune zoom (`1.0×–4.0×`) and position inside a circular crop editor (pinch/drag/slider, non-destructive re-editing), plus choose between **Small / Medium / Large** avatar display sizes. Includes a cute built-in vector bear fallback and a visibility toggle.
- **20 curated warm watercolor backgrounds + custom photos**: Browse 20 cohesive storybook watercolor themes (16 light & 4 night themes, each paired with a harmonious recommended text color) in a clean vertical list with tone filters, or pick any custom photo from your gallery.
- **Full readability controls**: Choose from 10 curated warm text colors, adjust dark/soft-white scrim opacity (`0%–70%`), apply smooth pure-Kotlin StackBlur (`0–25`), and toggle a soft center readability backdrop for busy photos.

### 3. Adaptive `1×1` to `2×2` Multi-Widget Support
- **4 dedicated responsive layouts**: Resizing a widget on your launcher seamlessly adapts across `1×1`, `2×1`, `1×2`, and `2×2` (capped at `2×2` via `maxResizeWidth` / `maxResizeHeight`).
- **Auto-sizing typography**: Uses Android `autoSizeTextType="uniform"` and dynamic digit scaling so long lunar dates, milestone pills, and 5-digit day counts (`10000+` days) never clip or overflow.
- **Independent multi-instance widgets**: Place as many widgets on your home screen as you like — each stores its own configuration and opens directly into its own live-preview editor when tapped.

### 4. Customizable Daily Auto-Refresh
- **User-configurable refresh time**: Defaults to `00:00`, with an in-app 24-hour time picker and quick presets (`00:00`, `06:30`, `07:30`, `08:00`) so you can schedule updates at midnight, before wake-up, or any exact minute for instant verification.
- **Multi-layer Doze-safe engine**: Combines `AlarmManager` (`setExactAndAllowWhileIdle` / `setAndAllowWhileIdle`), an automatic safety-net backup alarm, `WorkManager` daily + 2-hour catch-up workers, and an in-app permission health card (battery optimization whitelist + exact alarm status).

---

## Built-in Themes

All 20 built-in backgrounds feature uncluttered centers for effortless readability across `1×1` to `2×2` cards:

| 奶油云朵 (Cream Clouds) | 星月晚安 (Starry Moon) | 蜜桃彩虹 (Peach Rainbow) | 薄荷晴空 (Mint Breeze) |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_cream_clouds.jpg" width="150" alt="Cream Clouds" /> | <img src="app/src/main/res/drawable-nodpi/bg_starry_moon.jpg" width="150" alt="Starry Moon" /> | <img src="app/src/main/res/drawable-nodpi/bg_peach_rainbow.jpg" width="150" alt="Peach Rainbow" /> | <img src="app/src/main/res/drawable-nodpi/bg_mint_breeze.jpg" width="150" alt="Mint Breeze" /> |

| 暖阳蜂蜜 (Honey Sunshine) | 樱花牛奶 (Sakura Milk) | 薰衣草梦 (Lavender Dream) | 晚霞橘光 (Sunset Glow) |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_honey_sunshine.jpg" width="150" alt="Honey Sunshine" /> | <img src="app/src/main/res/drawable-nodpi/bg_sakura_milk.jpg" width="150" alt="Sakura Milk" /> | <img src="app/src/main/res/drawable-nodpi/bg_lavender_dream.jpg" width="150" alt="Lavender Dream" /> | <img src="app/src/main/res/drawable-nodpi/bg_sunset_glow.jpg" width="150" alt="Sunset Glow" /> |

| 极光星夜 (Aurora Night) | 海盐微风 (Ocean Breeze) | 暖秋奶油 (Autumn Cream) | 初雪暖冬 (Snowy Winter) |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_aurora_night.jpg" width="150" alt="Aurora Night" /> | <img src="app/src/main/res/drawable-nodpi/bg_ocean_breeze.jpg" width="150" alt="Ocean Breeze" /> | <img src="app/src/main/res/drawable-nodpi/bg_autumn_cream.jpg" width="150" alt="Autumn Cream" /> | <img src="app/src/main/res/drawable-nodpi/bg_snowy_winter.jpg" width="150" alt="Snowy Winter" /> |

| 草莓奶昔 (Strawberry Cream) | 晨露森语 (Eucalyptus Morning) | 热气球梦 (Hot Air Balloon) | 棉花糖云 (Cotton Candy Dusk) |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_strawberry_cream.jpg" width="150" alt="Strawberry Cream" /> | <img src="app/src/main/res/drawable-nodpi/bg_eucalyptus_morning.jpg" width="150" alt="Eucalyptus Morning" /> | <img src="app/src/main/res/drawable-nodpi/bg_hot_air_balloon.jpg" width="150" alt="Hot Air Balloon" /> | <img src="app/src/main/res/drawable-nodpi/bg_cotton_candy_dusk.jpg" width="150" alt="Cotton Candy Dusk" /> |

| 青柠气泡 (Lemon Soda) | 鲸鱼梦海 (Whale Lullaby) | 抹茶清风 (Matcha Garden) | 萤火仲夏 (Midnight Fireflies) |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable-nodpi/bg_lemon_soda.jpg" width="150" alt="Lemon Soda" /> | <img src="app/src/main/res/drawable-nodpi/bg_whale_lullaby.jpg" width="150" alt="Whale Lullaby" /> | <img src="app/src/main/res/drawable-nodpi/bg_matcha_garden.jpg" width="150" alt="Matcha Garden" /> | <img src="app/src/main/res/drawable-nodpi/bg_midnight_fireflies.jpg" width="150" alt="Midnight Fireflies" /> |

---

## Quick Start

**Requirements:** JDK 17, Android SDK (`compileSdk = 35`, `minSdk = 26`), and an Android 8.0+ device.

### 1. Clone, Test & Build

```bash
git clone https://github.com/lfzl000/born-days-widget.git
cd born-days-widget

# Point Gradle to your local Android SDK (if ANDROID_HOME is not set)
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties

# Run JVM unit tests and build debug APK
./gradlew testDebugUnitTest assembleDebug
```

### 2. Install via ADB

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

> [!TIP]
> You can pre-configure a default name, birthday, avatar, and theme inside the app first. When you drag the widget onto your home screen from the launcher's widget drawer, your saved preset is applied automatically.

---

## Configuration

### Adaptive Widget Layouts

| Size | Layout Focus | Shown Information |
| :---: | --- | --- |
| **`1×1`** | Compact Square | Circular avatar + bold day count + name |
| **`2×1`** | Horizontal Strip | Circular avatar on left + name, day count, and compact age subtitle on right |
| **`1×2`** | Vertical Card | Centered avatar + name + day count + frosted milestone pill |
| **`2×2`** | Full Showcase Card | Avatar, name & solar/lunar birth date header + hero day counter + full age & birthday countdown pill |

### Birthday Calendar Modes

| Mode | Date Picker & Header | Birthday Countdown Rules |
| --- | --- | --- |
| **Solar (阳历)** | Material 3 Gregorian date picker (`2025.08.20 出生`) | Annual Gregorian anniversary; Feb 29 clamps to Feb 28 in non-leap years. |
| **Lunar (农历)** | 3-column Chinese Lunar picker with leap-month & 29/30-day support (`农历2025年闰六月廿七`) | Matches the same lunar month/day each year; leap-month births fall back to the regular month in non-leap years, and 30th-day births clamp to the 29th in 29-day months. |

### Release Signing (`keystore.properties`)

Create a `keystore.properties` file in the repository root (already excluded by `.gitignore`):

```properties
storeFile=keystore/release.jks
storePassword=your-store-password
keyAlias=borndays
keyPassword=your-key-password
```

Then build the R8-minified, resource-shrunk release APK (~2.9 MB):

```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

> [!NOTE]
> Never commit `keystore.properties`, `*.jks`, or `*.keystore` files. Always back up your release keystore safely — future app updates must be signed with the same key to overwrite-install without losing widget data.

---

## Reliability & Privacy

- **100% offline & zero tracking**: Requests **no `INTERNET` permission**; all dates, preferences, and cropped photos remain strictly in app-private storage (`SharedPreferences` + `filesDir/widget_images/`).
- **Zero storage permission needed**: Uses Android's `PickVisualMedia` photo picker and copies downsampled, EXIF-rotated images into internal storage so widgets never break if original gallery photos are moved or temporary URI grants expire.
- **Automatic cleanup**: Deleting a widget removes its config and any unreferenced private image files safely.
- **Doze-safe overnight refresh**: Designed specifically to survive aggressive OEM background freezing (MIUI/HyperOS, OriginOS, ColorOS, HarmonyOS, One UI).

<details>
<summary><strong>How the 4-layer daily refresh engine works</strong></summary>

1. **Primary wake alarm (`AlarmManager`)**: Schedules `RTC_WAKEUP` at the user's configured `HH:mm:03` (default `00:00:03`) using `setExactAndAllowWhileIdle` when permitted, or `setAndAllowWhileIdle` as a zero-permission Doze-safe fallback.
2. **Safety-net backup alarm**: Schedules a secondary `AllowWhileIdle` alarm at `07:05` (for midnight/night schedules) or `+30 min` (for daytime schedules). If the primary alarm already updated today, it skips bitmap rendering cleanly.
3. **WorkManager redundancy**: Schedules both a daily one-time `MidnightUpdateWorker` and a lightweight 2-hour `PeriodicCatchupWorker` that redraws only when `lastRefreshedDate != LocalDate.now()`.
4. **System lifecycle hooks + health card**: Listens to `BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED`, and `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED` with `goAsync()` rendering, while the home dashboard surfaces one-tap buttons for battery optimization whitelisting (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) and exact alarm permission (`SCHEDULE_EXACT_ALARM`).

</details>

<details>
<summary><strong>Why hybrid RemoteViews + bounded bitmaps are used</strong></summary>

- Android's `AppWidgetManager.updateAppWidget` transfers `RemoteViews` over Binder IPC (~1 MB limit). `WidgetBitmapRenderer` renders aspect-matched rounded backgrounds (`200×200` to `340×340`) with pure-Kotlin StackBlur and scrim overlays plus compact circular avatars (`96×96` / `128×128`), keeping every Binder payload safely under ~530 KB while letting Android render razor-sharp native text on top across API 26–36.

</details>

---

## Development

### Project Structure

```text
born-days-widget/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── docs/logo.png                             # Rounded app icon for documentation
└── app/
    ├── build.gradle.kts                      # AGP 8.7 / Kotlin 2.0 / Compose / Release signing
    ├── proguard-rules.pro                    # R8 keep rules for AppWidget & Workers
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml           # Activities, WidgetProvider & broadcast filters
        │   ├── java/com/borndays/widget/
        │   │   ├── BornDaysApp.kt            # Application entry & scheduler bootstrap
        │   │   ├── model/WidgetModels.kt     # Config models, 20 themes, 10 color presets, size classes
        │   │   ├── domain/
        │   │   │   ├── BirthDateCalculator.kt    # Days-lived, age breakdown & birthday math
        │   │   │   └── ChineseLunarCalendar.kt   # Pure-Kotlin 1900–2100 lunar calendar engine
        │   │   ├── data/WidgetStorage.kt         # Per-widget JSON store & EXIF-safe image importer
        │   │   ├── widget/
        │   │   │   ├── BornDaysWidgetProvider.kt # Responsive AppWidgetProvider & goAsync refresh
        │   │   │   ├── WidgetBitmapRenderer.kt   # Center-crop, StackBlur, scrim & halo avatar
        │   │   │   ├── WidgetRefreshScheduler.kt # AlarmManager + WorkManager unified scheduler
        │   │   │   └── MidnightUpdateWorker.kt   # Daily & 2-hour periodic catch-up workers
        │   │   └── ui/
        │   │       ├── MainActivity.kt           # Dashboard, refresh health card & time picker
        │   │       ├── WidgetConfigActivity.kt   # Live WYSIWYG widget editor
        │   │       ├── components/
        │   │       │   ├── WidgetLivePreview.kt  # Real-time 1×1 / 2×1 / 1×2 / 2×2 preview
        │   │       │   └── LunarDatePickerDialog.kt # 3-column Chinese lunar date picker
        │   │       └── theme/WarmTheme.kt        # Warm cream & peach Material 3 palette
        │   └── res/
        │       ├── drawable-nodpi/           # 20 built-in watercolor backgrounds & adaptive icon art
        │       ├── layout/                   # 1×1, 2×1, 1×2, 2×2 & picker preview layouts
        │       └── xml/born_days_widget_info.xml # Widget sizing (min 1×1, max 2×2) & metadata
        └── test/java/com/borndays/widget/
            └── BirthDateCalculatorTest.kt    # JVM unit tests (solar, lunar, leap-month, scheduler)
```

### Common Commands

```bash
./gradlew testDebugUnitTest   # Run pure-JVM unit tests (date math, lunar calendar, scheduler)
./gradlew assembleDebug       # Build debug APK
./gradlew assembleRelease     # Build R8-minified & signed release APK
```

---

## License

[MIT](LICENSE)
