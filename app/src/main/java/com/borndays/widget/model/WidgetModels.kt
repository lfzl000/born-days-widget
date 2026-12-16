package com.borndays.widget.model

import androidx.annotation.DrawableRes
import com.borndays.widget.R
import java.time.LocalDate

enum class BuiltinBackground(
    val id: String,
    val label: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int,
    val recommendedTextColor: Int,
    val defaultOverlayDark: Boolean
) {
    CREAM_CLOUDS(
        id = "cream_clouds",
        label = "奶油云朵",
        subtitle = "暖黄柔云 · 温馨百搭",
        drawableRes = R.drawable.bg_cream_clouds,
        recommendedTextColor = 0xFF4E362E.toInt(),
        defaultOverlayDark = false
    ),
    STARRY_MOON(
        id = "starry_moon",
        label = "星月晚安",
        subtitle = "谧静夜空 · 弯月星尘",
        drawableRes = R.drawable.bg_starry_moon,
        recommendedTextColor = 0xFFFFFDF8.toInt(),
        defaultOverlayDark = true
    ),
    PEACH_RAINBOW(
        id = "peach_rainbow",
        label = "蜜桃彩虹",
        subtitle = "柔粉虹光 · 轻云漫卷",
        drawableRes = R.drawable.bg_peach_rainbow,
        recommendedTextColor = 0xFF5A3B31.toInt(),
        defaultOverlayDark = false
    ),
    MINT_BREEZE(
        id = "mint_breeze",
        label = "薄荷晴空",
        subtitle = "清透晴岚 · 雏菊草坡",
        drawableRes = R.drawable.bg_mint_breeze,
        recommendedTextColor = 0xFF2F4A40.toInt(),
        defaultOverlayDark = false
    ),
    HONEY_SUNSHINE(
        id = "honey_sunshine",
        label = "暖阳蜂蜜",
        subtitle = "晨光微曦 · 蜜糖星辉",
        drawableRes = R.drawable.bg_honey_sunshine,
        recommendedTextColor = 0xFF5E3F24.toInt(),
        defaultOverlayDark = false
    ),
    SAKURA_MILK(
        id = "sakura_milk",
        label = "樱花牛奶",
        subtitle = "落樱柔枝 · 奶白浅粉",
        drawableRes = R.drawable.bg_sakura_milk,
        recommendedTextColor = 0xFF5D3741.toInt(),
        defaultOverlayDark = false
    ),
    LAVENDER_DREAM(
        id = "lavender_dream",
        label = "薰衣草梦",
        subtitle = "淡紫花穗 · 朦胧星雾",
        drawableRes = R.drawable.bg_lavender_dream,
        recommendedTextColor = 0xFF4C3352.toInt(),
        defaultOverlayDark = false
    ),
    SUNSET_GLOW(
        id = "sunset_glow",
        label = "晚霞橘光",
        subtitle = "暮色橘云 · 暖金柔晖",
        drawableRes = R.drawable.bg_sunset_glow,
        recommendedTextColor = 0xFF543129.toInt(),
        defaultOverlayDark = false
    ),
    AURORA_NIGHT(
        id = "aurora_night",
        label = "极光星夜",
        subtitle = "深蓝极夜 · 翡紫极光",
        drawableRes = R.drawable.bg_aurora_night,
        recommendedTextColor = 0xFFFFFDF8.toInt(),
        defaultOverlayDark = true
    ),
    OCEAN_BREEZE(
        id = "ocean_breeze",
        label = "海盐微风",
        subtitle = "晴海浪花 · 贝壳轻语",
        drawableRes = R.drawable.bg_ocean_breeze,
        recommendedTextColor = 0xFF2C4659.toInt(),
        defaultOverlayDark = false
    ),
    AUTUMN_CREAM(
        id = "autumn_cream",
        label = "暖秋奶油",
        subtitle = "枫叶银杏 · 橡果秋意",
        drawableRes = R.drawable.bg_autumn_cream,
        recommendedTextColor = 0xFF5A3924.toInt(),
        defaultOverlayDark = false
    ),
    SNOWY_WINTER(
        id = "snowy_winter",
        label = "初雪暖冬",
        subtitle = "雪松静林 · 轻雪冬阳",
        drawableRes = R.drawable.bg_snowy_winter,
        recommendedTextColor = 0xFF2E4257.toInt(),
        defaultOverlayDark = false
    ),
    STRAWBERRY_CREAM(
        id = "strawberry_cream",
        label = "草莓奶昔",
        subtitle = "粉嫩莓果 · 奶油甜香",
        drawableRes = R.drawable.bg_strawberry_cream,
        recommendedTextColor = 0xFF63333D.toInt(),
        defaultOverlayDark = false
    ),
    EUCALYPTUS_MORNING(
        id = "eucalyptus_morning",
        label = "晨露森语",
        subtitle = "尤加利叶 · 浅雾晨露",
        drawableRes = R.drawable.bg_eucalyptus_morning,
        recommendedTextColor = 0xFF2D483A.toInt(),
        defaultOverlayDark = false
    ),
    HOT_AIR_BALLOON(
        id = "hot_air_balloon",
        label = "热气球梦",
        subtitle = "晴空漫游 · 童话气球",
        drawableRes = R.drawable.bg_hot_air_balloon,
        recommendedTextColor = 0xFF3C4B64.toInt(),
        defaultOverlayDark = false
    ),
    COTTON_CANDY_DUSK(
        id = "cotton_candy_dusk",
        label = "棉花糖云",
        subtitle = "粉蓝云海 · 梦幻微光",
        drawableRes = R.drawable.bg_cotton_candy_dusk,
        recommendedTextColor = 0xFF533B5C.toInt(),
        defaultOverlayDark = false
    ),
    LEMON_SODA(
        id = "lemon_soda",
        label = "青柠气泡",
        subtitle = "鲜柠微泡 · 明媚盛夏",
        drawableRes = R.drawable.bg_lemon_soda,
        recommendedTextColor = 0xFF3E4D2C.toInt(),
        defaultOverlayDark = false
    ),
    WHALE_LULLABY(
        id = "whale_lullaby",
        label = "鲸鱼梦海",
        subtitle = "深海蓝鲸 · 柔星入梦",
        drawableRes = R.drawable.bg_whale_lullaby,
        recommendedTextColor = 0xFFFFFDF8.toInt(),
        defaultOverlayDark = true
    ),
    MATCHA_GARDEN(
        id = "matcha_garden",
        label = "抹茶清风",
        subtitle = "青竹素雅 · 抹茶淡韵",
        drawableRes = R.drawable.bg_matcha_garden,
        recommendedTextColor = 0xFF364A32.toInt(),
        defaultOverlayDark = false
    ),
    MIDNIGHT_FIREFLIES(
        id = "midnight_fireflies",
        label = "萤火仲夏",
        subtitle = "森夜微萤 · 仲夏草影",
        drawableRes = R.drawable.bg_midnight_fireflies,
        recommendedTextColor = 0xFFFFFDF8.toInt(),
        defaultOverlayDark = true
    );

    companion object {
        fun fromId(id: String?): BuiltinBackground =
            entries.firstOrNull { it.id == id } ?: CREAM_CLOUDS
    }
}

enum class SubtitleMode(val id: String, val label: String) {
    AGE_AND_BIRTHDAY("age_and_birthday", "年龄 + 距生日"),
    AGE_ONLY("age_only", "仅显示岁数月龄"),
    NEXT_BIRTHDAY_ONLY("next_birthday_only", "仅距下次生日"),
    BIRTH_DATE_ONLY("birth_date_only", "仅出生日期"),
    NONE("none", "简洁隐藏");

    companion object {
        fun fromId(id: String?): SubtitleMode =
            entries.firstOrNull { it.id == id } ?: AGE_AND_BIRTHDAY
    }
}

enum class WidgetSizeClass(
    val label: String,
    val cellsW: Int,
    val cellsH: Int,
    val renderWidthPx: Int,
    val renderHeightPx: Int,
    val cornerRadiusPx: Float
) {
    SIZE_1X1("1×1", 1, 1, 200, 200, 44f),
    SIZE_2X1("2×1", 2, 1, 340, 168, 38f),
    SIZE_1X2("1×2", 1, 2, 168, 340, 38f),
    SIZE_2X2("2×2", 2, 2, 340, 340, 44f);

    companion object {
        fun fromDimensionsDp(widthDp: Int, heightDp: Int): WidgetSizeClass {
            val isWide = widthDp >= 112
            val isTall = heightDp >= 112
            return when {
                isWide && isTall -> SIZE_2X2
                isWide && !isTall -> SIZE_2X1
                !isWide && isTall -> SIZE_1X2
                else -> SIZE_1X1
            }
        }
    }
}

data class TextColorPreset(
    val label: String,
    val colorInt: Int
)

val TEXT_COLOR_PRESETS = listOf(
    TextColorPreset("暖可可", 0xFF4E362E.toInt()),
    TextColorPreset("奶油白", 0xFFFFFDF8.toInt()),
    TextColorPreset("深炭棕", 0xFF28201E.toInt()),
    TextColorPreset("焦糖棕", 0xFF7A4B2E.toInt()),
    TextColorPreset("森林绿", 0xFF2F4A40.toInt()),
    TextColorPreset("深海蓝", 0xFF2C4659.toInt()),
    TextColorPreset("温柔紫", 0xFF4C3352.toInt()),
    TextColorPreset("梅子棕", 0xFF5D3741.toInt()),
    TextColorPreset("柔雾金", 0xFFFFF1C1.toInt()),
    TextColorPreset("樱花粉", 0xFFFFE4EC.toInt())
)

enum class AvatarSizePreset(
    val id: String,
    val label: String,
    val dp1x1: Float,
    val dp2x1: Float,
    val dp1x2: Float,
    val dp2x2: Float
) {
    SMALL("small", "偏小", 24f, 38f, 36f, 33f),
    MEDIUM("medium", "标准", 28f, 46f, 42f, 38f),
    LARGE("large", "偏大", 32f, 52f, 48f, 45f);

    companion object {
        fun fromId(id: String?): AvatarSizePreset =
            entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

data class WidgetConfig(
    val appWidgetId: Int,
    val name: String = "小糯米",
    val birthDateIso: String = LocalDate.now().minusDays(99).toString(),
    val useLunarBirthday: Boolean = false,
    val inclusiveFirstDay: Boolean = true,
    val avatarPath: String? = null,
    val avatarScale: Float = 1.0f,
    val avatarOffsetX: Float = 0.0f,
    val avatarOffsetY: Float = 0.0f,
    val avatarSizePreset: AvatarSizePreset = AvatarSizePreset.MEDIUM,
    val showAvatar: Boolean = true,
    val useCustomBackground: Boolean = false,
    val builtinBackgroundId: String = BuiltinBackground.CREAM_CLOUDS.id,
    val customBackgroundPath: String? = null,
    val textColor: Int = BuiltinBackground.CREAM_CLOUDS.recommendedTextColor,
    val overlayAlpha: Float = 0.0f,
    val overlayIsDark: Boolean = true,
    val blurRadius: Int = 0,
    val subtitleMode: SubtitleMode = SubtitleMode.AGE_AND_BIRTHDAY,
    val softTextBackdrop: Boolean = false
) {
    fun parsedBirthDate(): LocalDate {
        return runCatching { LocalDate.parse(birthDateIso) }
            .getOrElse { LocalDate.now() }
    }

    fun builtinBackground(): BuiltinBackground = BuiltinBackground.fromId(builtinBackgroundId)
}
