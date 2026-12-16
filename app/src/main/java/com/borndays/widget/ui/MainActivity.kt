package com.borndays.widget.ui

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.borndays.widget.R
import com.borndays.widget.data.WidgetStorage
import com.borndays.widget.domain.BirthDateCalculator
import com.borndays.widget.model.WidgetConfig
import com.borndays.widget.model.WidgetSizeClass
import com.borndays.widget.ui.components.WidgetLivePreview
import com.borndays.widget.ui.theme.BornDaysTheme
import com.borndays.widget.ui.theme.WarmColors
import com.borndays.widget.widget.BornDaysWidgetProvider
import com.borndays.widget.widget.WidgetRefreshScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var activeWidgets by mutableStateOf<List<WidgetConfig>>(emptyList())
    private var templateConfig by mutableStateOf(WidgetConfig(appWidgetId = WidgetStorage.TEMPLATE_WIDGET_ID))
    private var showAddGuide by mutableStateOf(false)
    private var showRefreshTimePicker by mutableStateOf(false)
    private var ignoringBatteryOpt by mutableStateOf(false)
    private var canScheduleExactAlarm by mutableStateOf(true)
    private var lastRefreshedLabel by mutableStateOf<String?>(null)
    private var refreshHour by mutableIntStateOf(0)
    private var refreshMinute by mutableIntStateOf(0)
    private var nextTriggerLabel by mutableStateOf("明天 00:00")

    // Detects whether the launcher silently dropped requestPinAppWidget (window never lost focus)
    private var awaitingSystemPinDialog = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WidgetRefreshScheduler.scheduleAll(this)

        setContent {
            BornDaysTheme {
                MainDashboardScreen(
                    widgets = activeWidgets,
                    templateConfig = templateConfig,
                    showAddGuide = showAddGuide,
                    showRefreshTimePicker = showRefreshTimePicker,
                    ignoringBatteryOpt = ignoringBatteryOpt,
                    canScheduleExactAlarm = canScheduleExactAlarm,
                    lastRefreshedLabel = lastRefreshedLabel,
                    refreshHour = refreshHour,
                    refreshMinute = refreshMinute,
                    nextTriggerLabel = nextTriggerLabel,
                    onDismissAddGuide = { showAddGuide = false },
                    onOpenRefreshTimePicker = { showRefreshTimePicker = true },
                    onDismissRefreshTimePicker = { showRefreshTimePicker = false },
                    onConfirmRefreshTime = { hour, minute ->
                        showRefreshTimePicker = false
                        WidgetStorage.setRefreshTime(this, hour, minute)
                        WidgetRefreshScheduler.scheduleAll(this)
                        reloadWidgets()
                        val formatted = WidgetStorage.formatRefreshTime(hour, minute)
                        val nextDesc = WidgetRefreshScheduler.describeNextTrigger(this)
                        Toast.makeText(
                            this,
                            "已设为每天 $formatted 自动刷新（下次：$nextDesc）",
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    onAddWidgetToHome = { requestPinNewWidget() },
                    onOpenTemplateEditor = { openWidgetEditor(WidgetStorage.TEMPLATE_WIDGET_ID) },
                    onEditWidget = { widgetId -> openWidgetEditor(widgetId) },
                    onRequestBatteryOptWhitelist = { requestIgnoreBatteryOptimization() },
                    onRequestExactAlarmPermission = { requestExactAlarmPermission() },
                    onOpenAppSettings = { openAppPermissionSettings() },
                    onRefreshAll = {
                        BornDaysWidgetProvider.refreshAllWidgets(this)
                        WidgetRefreshScheduler.scheduleAll(this)
                        reloadWidgets()
                        Toast.makeText(this, "已刷新全部桌面小组件", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        BornDaysWidgetProvider.refreshAllWidgets(this)
        WidgetRefreshScheduler.scheduleAll(this)
        reloadWidgets()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus && awaitingSystemPinDialog) {
            // System pin dialog genuinely appeared and took focus
            awaitingSystemPinDialog = false
        }
    }

    private fun reloadWidgets() {
        val activeIds = BornDaysWidgetProvider.getActiveWidgetIds(this)
        activeWidgets = activeIds.map { id ->
            WidgetStorage.loadConfigOrDefault(this, id)
        }
        templateConfig = WidgetStorage.loadConfigOrDefault(this, WidgetStorage.TEMPLATE_WIDGET_ID)
        ignoringBatteryOpt = WidgetRefreshScheduler.isIgnoringBatteryOptimizations(this)
        canScheduleExactAlarm = WidgetRefreshScheduler.canScheduleExactAlarms(this)
        lastRefreshedLabel = WidgetStorage.getLastRefreshedLabel(this)
        val (h, m) = WidgetStorage.getRefreshTime(this)
        refreshHour = h
        refreshMinute = m
        nextTriggerLabel = WidgetRefreshScheduler.describeNextTrigger(this)
    }

    @SuppressLint("BatteryLife")
    private fun requestIgnoreBatteryOptimization() {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:$packageName")
        }
        runCatching { startActivity(intent) }
            .onFailure { openAppPermissionSettings() }
    }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:$packageName")
            }
            runCatching { startActivity(intent) }
                .onFailure { openAppPermissionSettings() }
        }
    }

    private fun openWidgetEditor(appWidgetId: Int) {
        val intent = Intent(this, WidgetConfigActivity::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(WidgetConfigActivity.EXTRA_EDIT_EXISTING, true)
        }
        startActivity(intent)
    }

    private fun openAppPermissionSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        runCatching { startActivity(intent) }
            .onFailure {
                Toast.makeText(this, "请手动打开系统「设置 → 应用管理 → 成长小组件」", Toast.LENGTH_LONG).show()
            }
    }

    private fun requestPinNewWidget() {
        val manager = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, BornDaysWidgetProvider::class.java)

        if (!manager.isRequestPinAppWidgetSupported) {
            showAddGuide = true
            return
        }

        val callbackIntent = Intent(this, BornDaysWidgetProvider::class.java).apply {
            action = BornDaysWidgetProvider.ACTION_PIN_SUCCESS
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val successCallback = PendingIntent.getBroadcast(this, 9001, callbackIntent, flags)

        val extras = Bundle().apply {
            putParcelable(
                AppWidgetManager.EXTRA_APPWIDGET_PREVIEW,
                BornDaysWidgetProvider.buildPreviewRemoteViews(this@MainActivity, templateConfig)
            )
        }

        awaitingSystemPinDialog = true
        val requested = runCatching {
            manager.requestPinAppWidget(provider, extras, successCallback)
        }.getOrDefault(false)

        if (!requested) {
            awaitingSystemPinDialog = false
            showAddGuide = true
            return
        }

        // Some Android launchers silently block requestPinAppWidget when shortcut permission is off.
        // If our window still keeps focus after 650ms, no system dialog appeared -> show guide!
        lifecycleScope.launch {
            delay(650)
            if (awaitingSystemPinDialog && !isFinishing) {
                awaitingSystemPinDialog = false
                showAddGuide = true
            }
        }
    }
}

@Composable
private fun MainDashboardScreen(
    widgets: List<WidgetConfig>,
    templateConfig: WidgetConfig,
    showAddGuide: Boolean,
    showRefreshTimePicker: Boolean,
    ignoringBatteryOpt: Boolean,
    canScheduleExactAlarm: Boolean,
    lastRefreshedLabel: String?,
    refreshHour: Int,
    refreshMinute: Int,
    nextTriggerLabel: String,
    onDismissAddGuide: () -> Unit,
    onOpenRefreshTimePicker: () -> Unit,
    onDismissRefreshTimePicker: () -> Unit,
    onConfirmRefreshTime: (Int, Int) -> Unit,
    onAddWidgetToHome: () -> Unit,
    onOpenTemplateEditor: () -> Unit,
    onEditWidget: (Int) -> Unit,
    onRequestBatteryOptWhitelist: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRefreshAll: () -> Unit
) {
    if (showAddGuide) {
        AddWidgetGuideDialog(
            onDismiss = onDismissAddGuide,
            onOpenSettings = {
                onDismissAddGuide()
                onOpenAppSettings()
            },
            onEditTemplate = {
                onDismissAddGuide()
                onOpenTemplateEditor()
            }
        )
    }

    if (showRefreshTimePicker) {
        AutoRefreshTimePickerDialog(
            initialHour = refreshHour,
            initialMinute = refreshMinute,
            onDismiss = onDismissRefreshTimePicker,
            onConfirm = onConfirmRefreshTime
        )
    }

    Scaffold(
        containerColor = WarmColors.CreamCanvas,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground_art),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "成长小组件",
                        color = WarmColors.CocoaText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "记录每一天温暖的陪伴",
                        color = WarmColors.MutedTaupe,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onRefreshAll) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新",
                        tint = WarmColors.PeachPrimary
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Primary Actions Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onAddWidgetToHome,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmColors.PeachPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "添加新小组件到桌面",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenTemplateEditor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, WarmColors.PeachPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = WarmColors.PeachPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "先定制名字 / 头像 / 背景样式",
                            color = WarmColors.PeachPrimaryDark,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (widgets.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmColors.CardSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenTemplateEditor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            WidgetLivePreview(
                                config = templateConfig,
                                sizeClass = WidgetSizeClass.SIZE_2X2
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "轻点预览卡片，先自定义你的专属样式",
                                color = WarmColors.CocoaText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "在手机桌面双指捏合或长按空白处 → 小组件 / 窗口小工具 → 找到「成长小组件」拖到桌面，即可直接生效。",
                                color = WarmColors.MutedTaupe,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = "桌面上的小组件（共 ${widgets.size} 个）",
                        color = WarmColors.CocoaText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }

                items(widgets, key = { it.appWidgetId }) { config ->
                    ActiveWidgetRowCard(
                        config = config,
                        onClick = { onEditWidget(config.appWidgetId) }
                    )
                }
            }

            // Auto-refresh health check & custom time card
            item {
                AutoRefreshHealthCard(
                    ignoringBatteryOpt = ignoringBatteryOpt,
                    canScheduleExactAlarm = canScheduleExactAlarm,
                    lastRefreshedLabel = lastRefreshedLabel,
                    refreshTimeFormatted = WidgetStorage.formatRefreshTime(refreshHour, refreshMinute),
                    nextTriggerLabel = nextTriggerLabel,
                    onEditRefreshTime = onOpenRefreshTimePicker,
                    onRequestBatteryOptWhitelist = onRequestBatteryOptWhitelist,
                    onRequestExactAlarmPermission = onRequestExactAlarmPermission
                )
            }

            // General Android Usage Tips Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmColors.SoftPeachSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = WarmColors.PeachPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "使用小贴士",
                                color = WarmColors.CocoaText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "• 从桌面直接添加：桌面双指捏合或长按空白处 → 小组件 / 窗口小工具 → 找到「成长小组件」拖到桌面。\n• 开启一键添加弹窗：点下方按钮进入应用权限 → 开启「桌面快捷方式」，之后点上方按钮即可弹出系统添加框。\n• 自由缩放至最大 2×2：长按桌面小组件松手后拖动边框即可切换 1×1 / 2×1 / 1×2 / 2×2。\n• 零点自动更新：在系统耗电管理中允许后台运行与自启动，确保每天 00:00 准时 +1 天。",
                            color = WarmColors.MutedTaupe,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        OutlinedButton(
                            onClick = onOpenAppSettings,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = WarmColors.PeachPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "打开应用权限设置（桌面快捷方式 / 后台）",
                                color = WarmColors.PeachPrimaryDark,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun AutoRefreshHealthCard(
    ignoringBatteryOpt: Boolean,
    canScheduleExactAlarm: Boolean,
    lastRefreshedLabel: String?,
    refreshTimeFormatted: String,
    nextTriggerLabel: String,
    onEditRefreshTime: () -> Unit,
    onRequestBatteryOptWhitelist: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit
) {
    val allReady = ignoringBatteryOpt && canScheduleExactAlarm
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allReady) Color(0xFFF3FAF4) else Color(0xFFFFF8EE)
        ),
        border = BorderStroke(
            1.dp,
            if (allReady) Color(0xFFC8E6CC) else WarmColors.WarmDivider
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (allReady) Icons.Rounded.CheckCircle else Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = if (allReady) Color(0xFF3A8D4F) else WarmColors.PeachPrimary,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (allReady) "每日自动刷新已全面就绪" else "开启权限，确保每天准时自动刷新",
                    color = WarmColors.CocoaText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Custom daily auto-refresh time selector row
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, if (allReady) Color(0xFFD6EBD9) else WarmColors.WarmDivider),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onEditRefreshTime)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = WarmColors.PeachPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "每日自动刷新时间",
                            color = WarmColors.CocoaText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "下次计划：$nextTriggerLabel",
                            color = WarmColors.MutedTaupe,
                            fontSize = 11.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarmColors.SoftPeachSurface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = refreshTimeFormatted,
                                color = WarmColors.PeachPrimaryDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "修改刷新时间",
                                tint = WarmColors.PeachPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            if (allReady) {
                Text(
                    text = buildString {
                        append("已启用每日 $refreshTimeFormatted 精确唤醒 + 兜底补刷 + 定时巡检。")
                        if (!lastRefreshedLabel.isNullOrBlank()) {
                            append("上次刷新：$lastRefreshedLabel")
                        }
                    },
                    color = Color(0xFF4B6B53),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            } else {
                Text(
                    text = "手机夜间休眠会默认冻结后台，导致隔天未自动刷新。点下方按钮开启后即可按设定时间准时更新：",
                    color = WarmColors.MutedTaupe,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!ignoringBatteryOpt) {
                        Button(
                            onClick = onRequestBatteryOptWhitelist,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WarmColors.PeachPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BatteryChargingFull,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("允许后台不休眠", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (!canScheduleExactAlarm) {
                        OutlinedButton(
                            onClick = onRequestExactAlarmPermission,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            border = BorderStroke(1.dp, WarmColors.PeachPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = WarmColors.PeachPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "开启精确闹钟",
                                color = WarmColors.PeachPrimaryDark,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (!lastRefreshedLabel.isNullOrBlank()) {
                    Text(
                        text = "上次刷新：$lastRefreshedLabel",
                        color = WarmColors.MutedTaupe,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AutoRefreshTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val timeState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    val quickPresets = listOf(
        Triple("00:00（默认）", 0, 0),
        Triple("06:30", 6, 30),
        Triple("07:30", 7, 30),
        Triple("08:00", 8, 0)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmColors.CreamCanvas,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = "设置每日自动刷新时间",
                    color = WarmColors.CocoaText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "默认 00:00，也可设为早上起床前或任意测试时间",
                    color = WarmColors.MutedTaupe,
                    fontSize = 12.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickPresets.forEach { (label, h, m) ->
                        val isMatch = timeState.hour == h && timeState.minute == m
                        FilterChip(
                            selected = isMatch,
                            onClick = {
                                timeState.hour = h
                                timeState.minute = m
                            },
                            label = { Text(label, fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmColors.SoftPeachSurface,
                                selectedLabelColor = WarmColors.PeachPrimaryDark
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = WarmColors.WarmDivider)
                Spacer(Modifier.height(14.dp))
                TimePicker(
                    state = timeState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = WarmColors.SoftPeachSurface,
                        selectorColor = WarmColors.PeachPrimary,
                        timeSelectorSelectedContainerColor = WarmColors.SoftPeachSurface,
                        timeSelectorSelectedContentColor = WarmColors.PeachPrimaryDark,
                        timeSelectorUnselectedContainerColor = Color.White,
                        timeSelectorUnselectedContentColor = WarmColors.CocoaText
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(timeState.hour, timeState.minute) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarmColors.PeachPrimary)
            ) {
                Text("保存时间", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = WarmColors.MutedTaupe)
            }
        }
    )
}

@Composable
private fun AddWidgetGuideDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditTemplate: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmColors.CreamCanvas,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "添加桌面小组件指引",
                color = WarmColors.CocoaText,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "部分手机系统默认会限制第三方应用主动弹出“添加到桌面”的系统弹窗，你可以通过以下任一方式添加：",
                    color = WarmColors.MutedTaupe,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarmColors.SoftPeachSurface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "方法一：从手机桌面直接拖出（推荐）",
                            color = WarmColors.CocoaText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "1. 返回手机桌面，双指捏合或长按桌面空白处\n2. 打开「小组件 / 窗口小工具 / 微件」列表\n3. 找到「成长小组件 → 暖光成长天数」拖到桌面",
                            color = WarmColors.CocoaText,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "方法二：开启一键弹窗权限",
                            color = WarmColors.CocoaText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "点下方「去开启权限」→ 权限 → 打开「桌面快捷方式」，返回后再点添加按钮就会弹出系统确认框。",
                            color = WarmColors.MutedTaupe,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarmColors.PeachPrimary)
            ) {
                Text("去开启权限")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onEditTemplate) {
                    Text("先配好样式", color = WarmColors.PeachPrimaryDark)
                }
                TextButton(onClick = onDismiss) {
                    Text("知道了", color = WarmColors.MutedTaupe)
                }
            }
        }
    )
}

@Composable
private fun ActiveWidgetRowCard(
    config: WidgetConfig,
    onClick: () -> Unit
) {
    val metrics = BirthDateCalculator.calculate(
        birthDate = config.parsedBirthDate(),
        inclusiveFirstDay = config.inclusiveFirstDay,
        useLunarBirthday = config.useLunarBirthday
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WarmColors.CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                WidgetLivePreview(
                    config = config,
                    sizeClass = WidgetSizeClass.SIZE_1X1
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = config.name.ifBlank { "小宝贝" },
                    color = WarmColors.CocoaText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (metrics.isFuture) {
                        "${metrics.widgetHeaderBirthText} · 还有 ${metrics.daysCount} 天"
                    } else {
                        "${if (config.useLunarBirthday) metrics.formattedLunarBirthDate else metrics.formattedBirthDate} · 第 ${metrics.daysCount} 天"
                    },
                    color = WarmColors.PeachPrimaryDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${metrics.ageText} · ${metrics.nextBirthdayText}",
                    color = WarmColors.MutedTaupe,
                    fontSize = 12.sp
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarmColors.SoftPeachSurface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "编辑",
                        tint = WarmColors.PeachPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "编辑",
                        color = WarmColors.PeachPrimaryDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
