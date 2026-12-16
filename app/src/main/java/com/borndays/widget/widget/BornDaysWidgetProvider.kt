package com.borndays.widget.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.borndays.widget.R
import com.borndays.widget.data.WidgetStorage
import com.borndays.widget.domain.BirthDateCalculator
import com.borndays.widget.model.WidgetConfig
import com.borndays.widget.model.WidgetSizeClass
import com.borndays.widget.ui.WidgetConfigActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class BornDaysWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
        WidgetRefreshScheduler.scheduleAll(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        for (appWidgetId in appWidgetIds) {
            WidgetStorage.deleteConfig(context, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetRefreshScheduler.scheduleAll(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetRefreshScheduler.cancelAll(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val isExactAlarmPermChanged = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED

        val shouldHandle = isExactAlarmPermChanged || action in setOf(
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            ACTION_MIDNIGHT_ALARM,
            ACTION_MORNING_BACKUP_ALARM,
            ACTION_REFRESH_ALL,
            ACTION_PIN_SUCCESS
        )
        if (!shouldHandle) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.Default).launch {
            try {
                if (action == ACTION_MORNING_BACKUP_ALARM) {
                    val today = LocalDate.now().toString()
                    if (WidgetStorage.getLastRefreshedDate(appContext) != today) {
                        refreshAllWidgets(appContext)
                    }
                } else {
                    refreshAllWidgets(appContext)
                }
                WidgetRefreshScheduler.scheduleAll(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_ALL = "com.borndays.widget.ACTION_REFRESH_ALL"
        const val ACTION_PIN_SUCCESS = "com.borndays.widget.ACTION_PIN_SUCCESS"
        const val ACTION_MIDNIGHT_ALARM = "com.borndays.widget.ACTION_MIDNIGHT_ALARM"
        const val ACTION_MORNING_BACKUP_ALARM = "com.borndays.widget.ACTION_MORNING_BACKUP_ALARM"

        fun getActiveWidgetIds(context: Context): IntArray {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, BornDaysWidgetProvider::class.java)
            return manager.getAppWidgetIds(component)
        }

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = getActiveWidgetIds(context)
            for (id in ids) {
                updateWidget(context, manager, id)
            }
            if (ids.isNotEmpty()) {
                WidgetStorage.markRefreshedNow(context)
            }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            optionsOverride: Bundle? = null
        ) {
            val config = WidgetStorage.loadConfigOrDefault(context, appWidgetId)
            val options = optionsOverride ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
            val sizeClass = resolveSizeClass(options)
            val views = buildRemoteViews(context, appWidgetId, config, sizeClass)
            appWidgetManager.updateAppWidget(appWidgetId, views)
            WidgetStorage.markRefreshedNow(context)
        }

        fun resolveSizeClass(options: Bundle?): WidgetSizeClass {
            if (options == null) return WidgetSizeClass.SIZE_2X2
            val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
            val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)

            // Portrait orientation typically uses minWidth and maxHeight; if both are 0 default to 2x2
            val widthDp = if (minW > 0) minW else maxW
            val heightDp = if (maxH > 0) maxH else minH
            if (widthDp <= 0 || heightDp <= 0) return WidgetSizeClass.SIZE_2X2

            return WidgetSizeClass.fromDimensionsDp(widthDp, heightDp)
        }

        fun buildPreviewRemoteViews(context: Context, config: WidgetConfig): RemoteViews {
            return buildRemoteViews(context, config.appWidgetId, config, WidgetSizeClass.SIZE_2X2)
        }

        private fun buildRemoteViews(
            context: Context,
            appWidgetId: Int,
            config: WidgetConfig,
            sizeClass: WidgetSizeClass
        ): RemoteViews {
            val layoutId = when (sizeClass) {
                WidgetSizeClass.SIZE_1X1 -> R.layout.widget_layout_1x1
                WidgetSizeClass.SIZE_2X1 -> R.layout.widget_layout_2x1
                WidgetSizeClass.SIZE_1X2 -> R.layout.widget_layout_1x2
                WidgetSizeClass.SIZE_2X2 -> R.layout.widget_layout_2x2
            }

            val views = RemoteViews(context.packageName, layoutId)
            val metrics = BirthDateCalculator.calculate(
                birthDate = config.parsedBirthDate(),
                inclusiveFirstDay = config.inclusiveFirstDay,
                useLunarBirthday = config.useLunarBirthday
            )

            // 1. Background bitmap
            val bgBitmap = WidgetBitmapRenderer.renderBackgroundBitmap(context, config, sizeClass)
            views.setImageViewBitmap(R.id.iv_background, bgBitmap)

            // 2. Avatar bitmap & responsive size preset
            if (config.showAvatar) {
                val avatarSizePx = if (sizeClass == WidgetSizeClass.SIZE_1X1) 96 else 144
                val avatarBitmap = WidgetBitmapRenderer.renderCircularAvatar(context, config, avatarSizePx)
                views.setViewVisibility(R.id.iv_avatar, View.VISIBLE)
                views.setImageViewBitmap(R.id.iv_avatar, avatarBitmap)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val avatarDp = when (sizeClass) {
                        WidgetSizeClass.SIZE_1X1 -> config.avatarSizePreset.dp1x1
                        WidgetSizeClass.SIZE_2X1 -> config.avatarSizePreset.dp2x1
                        WidgetSizeClass.SIZE_1X2 -> config.avatarSizePreset.dp1x2
                        WidgetSizeClass.SIZE_2X2 -> config.avatarSizePreset.dp2x2
                    }
                    views.setViewLayoutWidth(R.id.iv_avatar, avatarDp, TypedValue.COMPLEX_UNIT_DIP)
                    views.setViewLayoutHeight(R.id.iv_avatar, avatarDp, TypedValue.COMPLEX_UNIT_DIP)
                }
            } else {
                views.setViewVisibility(R.id.iv_avatar, View.GONE)
            }

            // 3. Text colors (primary + softer 78% alpha secondary)
            val primaryColor = config.textColor
            val secondaryColor = withAlpha(primaryColor, 0.78f)
            val isLightText = WidgetBitmapRenderer.isColorLight(primaryColor)
            val pillDrawable = if (isLightText) R.drawable.widget_pill_dark else R.drawable.widget_pill_light

            val displayName = config.name.ifBlank { "小宝贝" }
            val daysStr = metrics.daysCount.toString()

            views.setTextViewText(R.id.tv_name, displayName)
            views.setTextColor(R.id.tv_name, primaryColor)

            views.setTextViewText(R.id.tv_days, daysStr)
            views.setTextColor(R.id.tv_days, primaryColor)
            views.setTextColor(R.id.tv_days_unit, primaryColor)

            // Adaptive number size for 4-5+ digit day counts (e.g. adults 10,000+ days)
            val numberSizeSp = computeDaysFontSizeSp(sizeClass, daysStr.length)
            views.setTextViewTextSize(R.id.tv_days, TypedValue.COMPLEX_UNIT_SP, numberSizeSp)

            when (sizeClass) {
                WidgetSizeClass.SIZE_1X1 -> {
                    // Compact: avatar + days + name only
                }
                WidgetSizeClass.SIZE_2X1 -> {
                    views.setTextViewText(R.id.tv_prefix, metrics.prefixLabelCompact)
                    views.setTextColor(R.id.tv_prefix, secondaryColor)

                    val sub = metrics.buildSubtitle(config.subtitleMode, compact = true)
                    if (sub.isBlank()) {
                        views.setViewVisibility(R.id.tv_subtitle, View.GONE)
                    } else {
                        views.setViewVisibility(R.id.tv_subtitle, View.VISIBLE)
                        views.setTextViewText(R.id.tv_subtitle, sub)
                        views.setTextColor(R.id.tv_subtitle, secondaryColor)
                    }
                }
                WidgetSizeClass.SIZE_1X2 -> {
                    val prefixText = if (metrics.isFuture) "还有" else "已出生"
                    views.setTextViewText(R.id.tv_prefix, prefixText)
                    views.setTextColor(R.id.tv_prefix, secondaryColor)

                    val sub = metrics.buildSubtitle(config.subtitleMode, compact = true)
                    if (sub.isBlank()) {
                        views.setViewVisibility(R.id.tv_subtitle, View.GONE)
                    } else {
                        views.setViewVisibility(R.id.tv_subtitle, View.VISIBLE)
                        views.setTextViewText(R.id.tv_subtitle, sub)
                        views.setTextColor(R.id.tv_subtitle, primaryColor)
                        views.setInt(R.id.tv_subtitle, "setBackgroundResource", pillDrawable)
                    }
                }
                WidgetSizeClass.SIZE_2X2 -> {
                    views.setTextViewText(R.id.tv_birth_date, metrics.widgetHeaderBirthText)
                    views.setTextColor(R.id.tv_birth_date, secondaryColor)

                    views.setTextViewText(R.id.tv_prefix, metrics.prefixLabel2x2)
                    views.setTextColor(R.id.tv_prefix, secondaryColor)

                    val sub = metrics.buildSubtitle(config.subtitleMode, compact = false)
                    if (sub.isBlank()) {
                        views.setViewVisibility(R.id.tv_subtitle, View.GONE)
                    } else {
                        views.setViewVisibility(R.id.tv_subtitle, View.VISIBLE)
                        views.setTextViewText(R.id.tv_subtitle, sub)
                        views.setTextColor(R.id.tv_subtitle, primaryColor)
                        views.setInt(R.id.tv_subtitle, "setBackgroundResource", pillDrawable)
                    }
                }
            }

            // 4. Tap anywhere on widget -> open configuration page directly for THIS widget
            val editIntent = Intent(context, WidgetConfigActivity::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                putExtra(WidgetConfigActivity.EXTRA_EDIT_EXISTING, true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                editIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            return views
        }

        private fun computeDaysFontSizeSp(sizeClass: WidgetSizeClass, digits: Int): Float {
            return when (sizeClass) {
                WidgetSizeClass.SIZE_1X1 -> when {
                    digits >= 5 -> 13f
                    digits == 4 -> 15f
                    else -> 17f
                }
                WidgetSizeClass.SIZE_2X1 -> when {
                    digits >= 5 -> 18f
                    digits == 4 -> 21f
                    else -> 23f
                }
                WidgetSizeClass.SIZE_1X2 -> when {
                    digits >= 5 -> 16f
                    digits == 4 -> 19f
                    else -> 22f
                }
                WidgetSizeClass.SIZE_2X2 -> when {
                    digits >= 5 -> 26f
                    digits == 4 -> 30f
                    else -> 34f
                }
            }
        }

        private fun withAlpha(color: Int, factor: Float): Int {
            val alpha = (Color.alpha(color) * factor).toInt().coerceIn(0, 255)
            return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
        }
    }
}
