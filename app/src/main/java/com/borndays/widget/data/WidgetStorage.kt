package com.borndays.widget.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.borndays.widget.model.AvatarSizePreset
import com.borndays.widget.model.BuiltinBackground
import com.borndays.widget.model.SubtitleMode
import com.borndays.widget.model.WidgetConfig
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object WidgetStorage {
    private const val PREFS_NAME = "born_days_widget_configs"
    private const val KEY_PREFIX = "widget_"
    private const val KEY_LAST_REFRESH_DATE = "meta_last_refresh_date"
    private const val KEY_LAST_REFRESH_LABEL = "meta_last_refresh_label"
    private const val KEY_REFRESH_HOUR = "meta_refresh_hour"
    private const val KEY_REFRESH_MINUTE = "meta_refresh_minute"
    private const val IMAGE_DIR_NAME = "widget_images"
    const val TEMPLATE_WIDGET_ID = -100

    private val REFRESH_TIME_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")

    fun getRefreshTime(context: Context): Pair<Int, Int> {
        val p = prefs(context)
        val hour = p.getInt(KEY_REFRESH_HOUR, 0).coerceIn(0, 23)
        val minute = p.getInt(KEY_REFRESH_MINUTE, 0).coerceIn(0, 59)
        return hour to minute
    }

    fun setRefreshTime(context: Context, hour: Int, minute: Int) {
        prefs(context).edit()
            .putInt(KEY_REFRESH_HOUR, hour.coerceIn(0, 23))
            .putInt(KEY_REFRESH_MINUTE, minute.coerceIn(0, 59))
            .apply()
    }

    fun formatRefreshTime(hour: Int, minute: Int): String {
        return "%02d:%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun markRefreshedNow(context: Context) {
        val now = LocalDateTime.now()
        prefs(context).edit()
            .putString(KEY_LAST_REFRESH_DATE, now.toLocalDate().toString())
            .putString(KEY_LAST_REFRESH_LABEL, now.format(REFRESH_TIME_FMT))
            .apply()
    }

    fun getLastRefreshedDate(context: Context): String? {
        return prefs(context).getString(KEY_LAST_REFRESH_DATE, null)
    }

    fun getLastRefreshedLabel(context: Context): String? {
        return prefs(context).getString(KEY_LAST_REFRESH_LABEL, null)
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveConfig(context: Context, config: WidgetConfig) {
        val json = JSONObject().apply {
            put("appWidgetId", config.appWidgetId)
            put("name", config.name)
            put("birthDateIso", config.birthDateIso)
            put("useLunarBirthday", config.useLunarBirthday)
            put("inclusiveFirstDay", config.inclusiveFirstDay)
            put("avatarPath", config.avatarPath ?: JSONObject.NULL)
            put("avatarScale", config.avatarScale.toDouble())
            put("avatarOffsetX", config.avatarOffsetX.toDouble())
            put("avatarOffsetY", config.avatarOffsetY.toDouble())
            put("avatarSizePreset", config.avatarSizePreset.id)
            put("showAvatar", config.showAvatar)
            put("useCustomBackground", config.useCustomBackground)
            put("builtinBackgroundId", config.builtinBackgroundId)
            put("customBackgroundPath", config.customBackgroundPath ?: JSONObject.NULL)
            put("textColor", config.textColor)
            put("overlayAlpha", config.overlayAlpha.toDouble())
            put("overlayIsDark", config.overlayIsDark)
            put("blurRadius", config.blurRadius)
            put("subtitleMode", config.subtitleMode.id)
            put("softTextBackdrop", config.softTextBackdrop)
        }
        prefs(context).edit()
            .putString(KEY_PREFIX + config.appWidgetId, json.toString())
            .apply()
    }

    fun loadConfig(context: Context, appWidgetId: Int): WidgetConfig? {
        val raw = prefs(context).getString(KEY_PREFIX + appWidgetId, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            WidgetConfig(
                appWidgetId = appWidgetId,
                name = json.optString("name", "小糯米"),
                birthDateIso = json.optString("birthDateIso", LocalDate.now().minusDays(99).toString()),
                useLunarBirthday = json.optBoolean("useLunarBirthday", false),
                inclusiveFirstDay = json.optBoolean("inclusiveFirstDay", true),
                avatarPath = json.optString("avatarPath", "").takeIf { it.isNotBlank() && it != "null" },
                avatarScale = json.optDouble("avatarScale", 1.0).toFloat().coerceIn(1.0f, 4.0f),
                avatarOffsetX = json.optDouble("avatarOffsetX", 0.0).toFloat(),
                avatarOffsetY = json.optDouble("avatarOffsetY", 0.0).toFloat(),
                avatarSizePreset = AvatarSizePreset.fromId(json.optString("avatarSizePreset")),
                showAvatar = json.optBoolean("showAvatar", true),
                useCustomBackground = json.optBoolean("useCustomBackground", false),
                builtinBackgroundId = json.optString("builtinBackgroundId", BuiltinBackground.CREAM_CLOUDS.id),
                customBackgroundPath = json.optString("customBackgroundPath", "").takeIf { it.isNotBlank() && it != "null" },
                textColor = json.optInt("textColor", BuiltinBackground.CREAM_CLOUDS.recommendedTextColor),
                overlayAlpha = json.optDouble("overlayAlpha", 0.0).toFloat().coerceIn(0f, 0.7f),
                overlayIsDark = json.optBoolean("overlayIsDark", true),
                blurRadius = json.optInt("blurRadius", 0).coerceIn(0, 25),
                subtitleMode = SubtitleMode.fromId(json.optString("subtitleMode")),
                softTextBackdrop = json.optBoolean("softTextBackdrop", false)
            )
        }.getOrNull()
    }

    fun loadConfigOrDefault(context: Context, appWidgetId: Int): WidgetConfig {
        loadConfig(context, appWidgetId)?.let { return it }
        if (appWidgetId != TEMPLATE_WIDGET_ID) {
            loadConfig(context, TEMPLATE_WIDGET_ID)?.let { template ->
                return template.copy(appWidgetId = appWidgetId)
            }
        }
        return WidgetConfig(appWidgetId = appWidgetId)
    }

    fun deleteConfig(context: Context, appWidgetId: Int) {
        val existing = loadConfig(context, appWidgetId)
        prefs(context).edit().remove(KEY_PREFIX + appWidgetId).apply()
        existing?.avatarPath?.let { path ->
            if (!isPathReferencedByAnyConfig(context, path)) safeDeleteFile(path)
        }
        existing?.customBackgroundPath?.let { path ->
            if (!isPathReferencedByAnyConfig(context, path)) safeDeleteFile(path)
        }
    }

    fun listSavedWidgetIds(context: Context): List<Int> {
        return prefs(context).all.keys
            .filter { it.startsWith(KEY_PREFIX) }
            .mapNotNull { it.removePrefix(KEY_PREFIX).toIntOrNull() }
            .filter { it != TEMPLATE_WIDGET_ID }
            .sorted()
    }

    private fun isPathReferencedByAnyConfig(context: Context, path: String): Boolean {
        val allIds = prefs(context).all.keys
            .filter { it.startsWith(KEY_PREFIX) }
            .mapNotNull { it.removePrefix(KEY_PREFIX).toIntOrNull() }
        return allIds.any { id ->
            val cfg = loadConfig(context, id)
            cfg?.avatarPath == path || cfg?.customBackgroundPath == path
        }
    }

    /**
     * Copies a user-selected photo URI into private app storage, fixing EXIF orientation
     * and downsampling so the image never breaks after temporary URI permissions expire.
     */
    fun importImageFromUri(
        context: Context,
        sourceUri: Uri,
        appWidgetId: Int,
        kind: String, // "avatar" or "bg"
        maxDimensionPx: Int
    ): String? {
        return runCatching {
            val resolver = context.contentResolver

            // 1. Read image bounds
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            // 2. Compute power-of-2 sample size
            var sampleSize = 1
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > maxDimensionPx * 2) {
                sampleSize *= 2
            }

            // 3. Decode sampled bitmap
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            var bitmap = resolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return null

            // 4. Fix EXIF rotation (important for mobile camera photos)
            val orientation = resolver.openInputStream(sourceUri)?.use { input ->
                ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            bitmap = applyExifRotation(bitmap, orientation)

            // 5. Final exact scale down if still larger than maxDimensionPx
            val maxSide = maxOf(bitmap.width, bitmap.height)
            if (maxSide > maxDimensionPx) {
                val scale = maxDimensionPx.toFloat() / maxSide.toFloat()
                val scaledW = (bitmap.width * scale).toInt().coerceAtLeast(1)
                val scaledH = (bitmap.height * scale).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(bitmap, scaledW, scaledH, true)
                if (scaled !== bitmap) bitmap.recycle()
                bitmap = scaled
            }

            // 6. Save to app-private directory
            val dir = File(context.filesDir, IMAGE_DIR_NAME).apply { mkdirs() }
            val outFile = File(dir, "w_${appWidgetId}_${kind}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }
            bitmap.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun cleanupUnusedImage(context: Context, oldPath: String?, newPath: String?) {
        if (oldPath != null && oldPath != newPath && !isPathReferencedByAnyConfig(context, oldPath)) {
            safeDeleteFile(oldPath)
        }
    }

    private fun safeDeleteFile(path: String) {
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }

    private fun applyExifRotation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.preScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.preScale(-1f, 1f)
            }
            else -> return bitmap
        }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        return rotated
    }
}
