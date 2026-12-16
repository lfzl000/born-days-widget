package com.borndays.widget.ui

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.borndays.widget.data.WidgetStorage
import com.borndays.widget.domain.BirthDateCalculator
import com.borndays.widget.model.AvatarSizePreset
import com.borndays.widget.model.BuiltinBackground
import com.borndays.widget.model.SubtitleMode
import com.borndays.widget.model.TEXT_COLOR_PRESETS
import com.borndays.widget.model.WidgetConfig
import com.borndays.widget.model.WidgetSizeClass
import com.borndays.widget.ui.components.AvatarCropDialog
import com.borndays.widget.ui.components.LunarDatePickerDialog
import com.borndays.widget.ui.components.WidgetLivePreview
import com.borndays.widget.ui.theme.BornDaysTheme
import com.borndays.widget.ui.theme.WarmColors
import com.borndays.widget.widget.BornDaysWidgetProvider
import com.borndays.widget.widget.WidgetBitmapRenderer
import com.borndays.widget.widget.WidgetRefreshScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.roundToInt

class WidgetConfigActivity : ComponentActivity() {

    private var currentWidgetId by mutableStateOf(AppWidgetManager.INVALID_APPWIDGET_ID)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Default cancel result in case user backs out while adding a brand-new widget
        setResult(RESULT_CANCELED)
        loadFromIntent(intent)

        if (currentWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            Toast.makeText(this, "未找到对应的小组件，请从桌面重新添加", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val isTemplateMode = currentWidgetId == WidgetStorage.TEMPLATE_WIDGET_ID

        setContent {
            BornDaysTheme {
                WidgetConfigScreen(
                    appWidgetId = currentWidgetId,
                    isTemplateMode = isTemplateMode,
                    onClose = { finish() },
                    onSave = { updatedConfig, originalConfig ->
                        WidgetStorage.saveConfig(this, updatedConfig)
                        WidgetStorage.cleanupUnusedImage(this, originalConfig.avatarPath, updatedConfig.avatarPath)
                        WidgetStorage.cleanupUnusedImage(
                            this,
                            originalConfig.customBackgroundPath,
                            updatedConfig.customBackgroundPath
                        )

                        if (isTemplateMode) {
                            Toast.makeText(
                                this,
                                "已保存默认配置！从手机桌面拖出小组件将自动生效",
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        } else {
                            val manager = AppWidgetManager.getInstance(this)
                            BornDaysWidgetProvider.updateWidget(this, manager, currentWidgetId)
                            WidgetRefreshScheduler.scheduleAll(this)

                            val resultIntent = Intent().apply {
                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, currentWidgetId)
                            }
                            setResult(RESULT_OK, resultIntent)
                            Toast.makeText(this, "小组件已更新到桌面", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        loadFromIntent(intent)
    }

    private fun loadFromIntent(intent: Intent?) {
        val id = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        currentWidgetId = id
    }

    companion object {
        const val EXTRA_EDIT_EXISTING = "extra_edit_existing"
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WidgetConfigScreen(
    appWidgetId: Int,
    isTemplateMode: Boolean,
    onClose: () -> Unit,
    onSave: (WidgetConfig, WidgetConfig) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val originalConfig = remember(appWidgetId) {
        WidgetStorage.loadConfigOrDefault(context, appWidgetId)
    }
    var config by remember(appWidgetId) { mutableStateOf(originalConfig) }
    var previewSize by remember { mutableStateOf(WidgetSizeClass.SIZE_2X2) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showAvatarCropDialog by remember { mutableStateOf(false) }

    val metrics = BirthDateCalculator.calculate(
        birthDate = config.parsedBirthDate(),
        inclusiveFirstDay = config.inclusiveFirstDay,
        useLunarBirthday = config.useLunarBirthday
    )

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    WidgetStorage.importImageFromUri(context, uri, appWidgetId, "avatar", 960)
                }
                if (savedPath != null) {
                    config = config.copy(
                        avatarPath = savedPath,
                        avatarScale = 1.0f,
                        avatarOffsetX = 0.0f,
                        avatarOffsetY = 0.0f,
                        showAvatar = true
                    )
                    showAvatarCropDialog = true
                } else {
                    Toast.makeText(context, "读取头像失败，请重试", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val bgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    WidgetStorage.importImageFromUri(context, uri, appWidgetId, "bg", 840)
                }
                if (savedPath != null) {
                    config = config.copy(
                        useCustomBackground = true,
                        customBackgroundPath = savedPath,
                        // Give custom photo a gentle default scrim so text stays readable immediately
                        overlayAlpha = if (config.overlayAlpha < 0.12f) 0.18f else config.overlayAlpha
                    )
                } else {
                    Toast.makeText(context, "读取背景图失败，请重试", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val currentAvatarPath = config.avatarPath
    if (showAvatarCropDialog && !currentAvatarPath.isNullOrBlank()) {
        AvatarCropDialog(
            imagePath = currentAvatarPath,
            initialScale = config.avatarScale,
            initialOffsetX = config.avatarOffsetX,
            initialOffsetY = config.avatarOffsetY,
            onDismiss = { showAvatarCropDialog = false },
            onConfirm = { newScale, newOffsetX, newOffsetY ->
                config = config.copy(
                    avatarScale = newScale,
                    avatarOffsetX = newOffsetX,
                    avatarOffsetY = newOffsetY,
                    showAvatar = true
                )
                showAvatarCropDialog = false
            }
        )
    }

    if (showDatePicker) {
        if (config.useLunarBirthday) {
            LunarDatePickerDialog(
                initialSolarDate = config.parsedBirthDate(),
                onDismiss = { showDatePicker = false },
                onConfirm = { pickedSolar ->
                    config = config.copy(birthDateIso = pickedSolar.toString())
                    showDatePicker = false
                }
            )
        } else {
            val initialMillis = config.parsedBirthDate()
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val picked = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()
                                config = config.copy(birthDateIso = picked.toString())
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("确定", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("取消")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }

    Scaffold(
        containerColor = WarmColors.CreamCanvas,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "关闭",
                        tint = WarmColors.CocoaText
                    )
                }
                Text(
                    text = if (isTemplateMode) "预设小组件样式" else "定制成长小组件",
                    color = WarmColors.CocoaText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "最大 2×2",
                    color = WarmColors.PeachPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .background(WarmColors.SoftPeachSurface, RoundedCornerShape(99.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        },
        bottomBar = {
            Surface(
                color = WarmColors.CreamCanvas,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = { onSave(config, originalConfig) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmColors.PeachPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isTemplateMode) "保存预设（拖到桌面自动应用）" else "保存并更新桌面小组件",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Live Interactive Preview Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = WarmColors.SoftPeachSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.height(206.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        WidgetLivePreview(
                            config = config,
                            sizeClass = previewSize
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            WidgetSizeClass.SIZE_2X2,
                            WidgetSizeClass.SIZE_2X1,
                            WidgetSizeClass.SIZE_1X2,
                            WidgetSizeClass.SIZE_1X1
                        ).forEach { sizeOption ->
                            val selected = previewSize == sizeOption
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (selected) WarmColors.PeachPrimary else Color.White,
                                modifier = Modifier.clickable { previewSize = sizeOption }
                            ) {
                                Text(
                                    text = "预览 ${sizeOption.label}",
                                    color = if (selected) Color.White else WarmColors.CocoaText,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "提示：添加到桌面后，长按小组件拖动边框即可在 1×1 ~ 2×2 间自由调整",
                        color = WarmColors.MutedTaupe,
                        fontSize = 11.sp
                    )
                }
            }

            // 2. Basic Info Card (Name, Birth Date, First Day Rule, Subtitle)
            EditorSectionCard(title = "基本信息") {
                OutlinedTextField(
                    value = config.name,
                    onValueChange = { if (it.length <= 16) config = config.copy(name = it) },
                    label = { Text("名字 / 昵称") },
                    placeholder = { Text("例如：小糯米、乖宝") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmColors.PeachPrimary,
                        unfocusedBorderColor = WarmColors.WarmDivider,
                        focusedLabelColor = WarmColors.PeachPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                // Solar vs Lunar calendar selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "生日历法",
                        color = WarmColors.CocoaText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !config.useLunarBirthday,
                            onClick = { config = config.copy(useLunarBirthday = false) },
                            label = { Text("阳历（公历）", fontSize = 12.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmColors.SoftPeachSurface,
                                selectedLabelColor = WarmColors.PeachPrimaryDark
                            )
                        )
                        FilterChip(
                            selected = config.useLunarBirthday,
                            onClick = { config = config.copy(useLunarBirthday = true) },
                            label = { Text("农历（阴历）", fontSize = 12.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmColors.SoftPeachSurface,
                                selectedLabelColor = WarmColors.PeachPrimaryDark
                            )
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarmColors.CreamCanvas,
                    border = BorderStroke(1.dp, WarmColors.WarmDivider),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = WarmColors.PeachPrimary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (config.useLunarBirthday) "出生日期（农历）" else "出生日期（阳历）",
                                color = WarmColors.MutedTaupe,
                                fontSize = 12.sp
                            )
                            Text(
                                text = if (config.useLunarBirthday) metrics.formattedLunarBirthDate else metrics.formattedBirthDate,
                                color = WarmColors.CocoaText,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (config.useLunarBirthday) {
                                    "对应阳历 ${metrics.formattedBirthDate}"
                                } else {
                                    "对应${metrics.formattedLunarBirthDate}"
                                },
                                color = WarmColors.MutedTaupe,
                                fontSize = 11.5.sp
                            )
                        }
                        Text(
                            text = if (metrics.isFuture) "还有 ${metrics.daysCount} 天" else "第 ${metrics.daysCount} 天",
                            color = WarmColors.PeachPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(WarmColors.SoftPeachSurface, RoundedCornerShape(99.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "出生当天算第 1 天",
                            color = WarmColors.CocoaText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = if (config.inclusiveFirstDay) "今天出生显示「第 1 天」（推荐）" else "按整天差值计算，今天出生显示「0 天」",
                            color = WarmColors.MutedTaupe,
                            fontSize = 11.5.sp
                        )
                    }
                    Switch(
                        checked = config.inclusiveFirstDay,
                        onCheckedChange = { config = config.copy(inclusiveFirstDay = it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = WarmColors.PeachPrimary)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "副标题显示内容（2×2 卡片底部）",
                    color = WarmColors.MutedTaupe,
                    fontSize = 12.5.sp
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SubtitleMode.entries.forEach { mode ->
                        val selected = config.subtitleMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { config = config.copy(subtitleMode = mode) },
                            label = { Text(mode.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmColors.SoftPeachSurface,
                                selectedLabelColor = WarmColors.PeachPrimaryDark
                            )
                        )
                    }
                }
            }

            // 3. Avatar Card
            EditorSectionCard(title = "头像设置") {
                val avatarPreview by produceState<Bitmap?>(
                    initialValue = null,
                    key1 = config.avatarPath,
                    key2 = Triple(config.avatarScale, config.avatarOffsetX, config.avatarOffsetY)
                ) {
                    value = withContext(Dispatchers.Default) {
                        WidgetBitmapRenderer.renderCircularAvatar(context, config, 144)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(WarmColors.SoftPeachSurface)
                            .clickable {
                                if (config.avatarPath != null) {
                                    showAvatarCropDialog = true
                                } else {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarPreview != null) {
                            Image(
                                bitmap = avatarPreview!!.asImageBitmap(),
                                contentDescription = "头像预览",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Face,
                                contentDescription = null,
                                tint = WarmColors.PeachPrimary
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WarmColors.PeachPrimary)
                            ) {
                                Text(if (config.avatarPath != null) "更换头像" else "从相册选择", fontSize = 12.5.sp)
                            }

                            if (config.avatarPath != null) {
                                OutlinedButton(
                                    onClick = { showAvatarCropDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, WarmColors.PeachPrimary),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Crop,
                                        contentDescription = null,
                                        tint = WarmColors.PeachPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("调整位置/缩放", color = WarmColors.PeachPrimaryDark, fontSize = 12.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        config = config.copy(
                                            avatarPath = null,
                                            avatarScale = 1.0f,
                                            avatarOffsetX = 0.0f,
                                            avatarOffsetY = 0.0f
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text("默认", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "头像显示大小",
                        color = WarmColors.CocoaText,
                        fontSize = 13.5.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AvatarSizePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = config.avatarSizePreset == preset,
                                onClick = { config = config.copy(avatarSizePreset = preset) },
                                label = { Text(preset.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WarmColors.SoftPeachSurface,
                                    selectedLabelColor = WarmColors.PeachPrimaryDark
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "在小组件中显示头像",
                        color = WarmColors.MutedTaupe,
                        fontSize = 12.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = config.showAvatar,
                        onCheckedChange = { config = config.copy(showAvatar = it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = WarmColors.PeachPrimary)
                    )
                }
            }

            // 4. Backgrounds Gallery (6 Warm Built-in + Custom Photo)
            EditorSectionCard(title = "背景图（内置温馨插画 / 相册自定义）") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Custom photo picker tile first for quick access
                    item {
                        val isCustomSelected = config.useCustomBackground && config.customBackgroundPath != null
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                bgPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(WarmColors.SoftPeachSurface)
                                    .border(
                                        width = if (isCustomSelected) 2.5.dp else 1.dp,
                                        color = if (isCustomSelected) WarmColors.SelectedBorder else WarmColors.WarmDivider,
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "相册选图",
                                    tint = WarmColors.PeachPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = if (isCustomSelected) "更换相册图" else "相册选图",
                                color = if (isCustomSelected) WarmColors.PeachPrimaryDark else WarmColors.CocoaText,
                                fontSize = 11.5.sp,
                                fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    items(BuiltinBackground.entries) { preset ->
                        val isSelected = !config.useCustomBackground && config.builtinBackgroundId == preset.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                config = config.copy(
                                    useCustomBackground = false,
                                    builtinBackgroundId = preset.id,
                                    textColor = preset.recommendedTextColor,
                                    overlayIsDark = preset.defaultOverlayDark,
                                    overlayAlpha = 0f
                                )
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) WarmColors.SelectedBorder else WarmColors.WarmDivider,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Image(
                                    painter = painterResource(preset.drawableRes),
                                    contentDescription = preset.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(20.dp)
                                            .background(WarmColors.PeachPrimary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = preset.label,
                                color = if (isSelected) WarmColors.PeachPrimaryDark else WarmColors.CocoaText,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // 5. Visual Tuning Card (Text Color, Overlay Mask, Blur, Soft Backdrop)
            EditorSectionCard(title = "文字颜色与背景质感调节") {
                Text(
                    text = "文字颜色",
                    color = WarmColors.MutedTaupe,
                    fontSize = 12.5.sp
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(TEXT_COLOR_PRESETS) { preset ->
                        val selected = config.textColor == preset.colorInt
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                config = config.copy(textColor = preset.colorInt)
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.colorInt))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) WarmColors.PeachPrimary else WarmColors.WarmDivider,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    val checkTint = if (WidgetBitmapRenderer.isColorLight(preset.colorInt)) {
                                        WarmColors.CocoaText
                                    } else {
                                        Color.White
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = checkTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = preset.label,
                                fontSize = 10.5.sp,
                                color = if (selected) WarmColors.PeachPrimaryDark else WarmColors.MutedTaupe
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Scrim Overlay Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "背景遮罩浓度：${(config.overlayAlpha * 100).roundToInt()}%",
                        color = WarmColors.CocoaText,
                        fontSize = 13.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = config.overlayIsDark,
                            onClick = { config = config.copy(overlayIsDark = true) },
                            label = { Text("暗色", fontSize = 11.5.sp) }
                        )
                        FilterChip(
                            selected = !config.overlayIsDark,
                            onClick = { config = config.copy(overlayIsDark = false) },
                            label = { Text("柔白", fontSize = 11.5.sp) }
                        )
                    }
                }
                Slider(
                    value = config.overlayAlpha,
                    onValueChange = { config = config.copy(overlayAlpha = it) },
                    valueRange = 0f..0.7f,
                    colors = SliderDefaults.colors(
                        thumbColor = WarmColors.PeachPrimary,
                        activeTrackColor = WarmColors.PeachPrimary
                    )
                )

                Spacer(Modifier.height(6.dp))

                // Background Blur Slider
                Text(
                    text = "背景模糊度：${config.blurRadius}",
                    color = WarmColors.CocoaText,
                    fontSize = 13.5.sp
                )
                Slider(
                    value = config.blurRadius.toFloat(),
                    onValueChange = { config = config.copy(blurRadius = it.roundToInt()) },
                    valueRange = 0f..25f,
                    colors = SliderDefaults.colors(
                        thumbColor = WarmColors.PeachPrimary,
                        activeTrackColor = WarmColors.PeachPrimary
                    )
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "中心柔光护眼底衬",
                            color = WarmColors.CocoaText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "使用复杂照片做背景时，让中间数字更清晰",
                            color = WarmColors.MutedTaupe,
                            fontSize = 11.5.sp
                        )
                    }
                    Switch(
                        checked = config.softTextBackdrop,
                        onCheckedChange = { config = config.copy(softTextBackdrop = it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = WarmColors.PeachPrimary)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EditorSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WarmColors.CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                color = WarmColors.CocoaText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
