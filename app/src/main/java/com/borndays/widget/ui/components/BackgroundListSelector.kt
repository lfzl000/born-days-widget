package com.borndays.widget.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.borndays.widget.model.BuiltinBackground
import com.borndays.widget.model.WidgetConfig
import com.borndays.widget.ui.theme.WarmColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private enum class BackgroundFilter(val label: String) {
    ALL("全部"),
    LIGHT("浅色系"),
    DARK("夜色系")
}

@Composable
fun BackgroundListSelector(
    config: WidgetConfig,
    onPickCustomPhoto: () -> Unit,
    onSelectCustomExisting: () -> Unit,
    onSelectBuiltin: (BuiltinBackground) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(BackgroundFilter.ALL) }
    var expanded by remember { mutableStateOf(false) }

    val allEntries = BuiltinBackground.entries
    val lightCount = remember { allEntries.count { !it.defaultOverlayDark } }
    val darkCount = remember { allEntries.count { it.defaultOverlayDark } }

    val filteredEntries = remember(activeFilter) {
        when (activeFilter) {
            BackgroundFilter.ALL -> allEntries
            BackgroundFilter.LIGHT -> allEntries.filter { !it.defaultOverlayDark }
            BackgroundFilter.DARK -> allEntries.filter { it.defaultOverlayDark }
        }
    }

    val hasCustomPhoto = !config.customBackgroundPath.isNullOrBlank() && File(config.customBackgroundPath).exists()
    val isCustomSelected = config.useCustomBackground && hasCustomPhoto

    val customThumb by produceState<Bitmap?>(
        initialValue = null,
        key1 = config.customBackgroundPath
    ) {
        value = if (hasCustomPhoto) {
            withContext(Dispatchers.IO) {
                decodeThumbnail(config.customBackgroundPath!!, 160)
            }
        } else {
            null
        }
    }

    val currentSelectionLabel = if (isCustomSelected) {
        "相册自定义"
    } else {
        config.builtinBackground().label
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Current selection summary + quick tone filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "当前：$currentSelectionLabel",
                color = WarmColors.PeachPrimaryDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .background(WarmColors.SoftPeachSurface, RoundedCornerShape(99.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Text(
                text = "共 ${allEntries.size} 款水彩插画",
                color = WarmColors.MutedTaupe,
                fontSize = 11.5.sp
            )
        }

        // Custom gallery photo list item
        CustomBackgroundListRow(
            hasCustomPhoto = hasCustomPhoto,
            isSelected = isCustomSelected,
            thumbnail = customThumb,
            onRowClick = {
                if (hasCustomPhoto && !isCustomSelected) {
                    onSelectCustomExisting()
                } else {
                    onPickCustomPhoto()
                }
            },
            onPickClick = onPickCustomPhoto
        )

        // Tone filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                BackgroundFilter.ALL to "全部 ${allEntries.size}",
                BackgroundFilter.LIGHT to "浅色系 $lightCount",
                BackgroundFilter.DARK to "夜色系 $darkCount"
            ).forEach { (filter, label) ->
                FilterChip(
                    selected = activeFilter == filter,
                    onClick = { activeFilter = filter },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WarmColors.SoftPeachSurface,
                        selectedLabelColor = WarmColors.PeachPrimaryDark
                    )
                )
            }
        }

        // Vertical list of built-in watercolor backgrounds
        if (expanded || filteredEntries.size <= 5) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredEntries.forEach { preset ->
                    val isSelected = !config.useCustomBackground && config.builtinBackgroundId == preset.id
                    BuiltinBackgroundListRow(
                        preset = preset,
                        isSelected = isSelected,
                        onClick = { onSelectBuiltin(preset) }
                    )
                }
            }
        } else {
            val listState = rememberLazyListState()
            LaunchedEffect(activeFilter) {
                val selectedIdx = if (!config.useCustomBackground) {
                    filteredEntries.indexOfFirst { it.id == config.builtinBackgroundId }
                } else {
                    -1
                }
                if (selectedIdx > 0) {
                    listState.scrollToItem((selectedIdx - 1).coerceAtLeast(0))
                } else {
                    listState.scrollToItem(0)
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WarmColors.CreamCanvas,
                border = BorderStroke(1.dp, WarmColors.WarmDivider),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(344.dp)
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredEntries, key = { it.id }) { preset ->
                        val isSelected = !config.useCustomBackground && config.builtinBackgroundId == preset.id
                        BuiltinBackgroundListRow(
                            preset = preset,
                            isSelected = isSelected,
                            onClick = { onSelectBuiltin(preset) }
                        )
                    }
                }
            }
        }

        if (filteredEntries.size > 5) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (expanded) "收起为滚动列表" else "展开全部 ${filteredEntries.size} 款背景",
                        color = WarmColors.PeachPrimaryDark,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = WarmColors.PeachPrimaryDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomBackgroundListRow(
    hasCustomPhoto: Boolean,
    isSelected: Boolean,
    thumbnail: Bitmap?,
    onRowClick: () -> Unit,
    onPickClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) WarmColors.SoftPeachSurface else WarmColors.CreamCanvas,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) WarmColors.SelectedBorder else WarmColors.WarmDivider
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRowClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(WarmColors.SoftPeachSurface)
                    .border(1.dp, WarmColors.WarmDivider, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail.asImageBitmap(),
                        contentDescription = "相册背景预览",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "相册选图",
                        tint = WarmColors.PeachPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSelected) "相册自定义背景" else "从相册选择照片",
                    color = if (isSelected) WarmColors.PeachPrimaryDark else WarmColors.CocoaText,
                    fontSize = 14.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (hasCustomPhoto) "已导入本地照片，可叠加遮罩与模糊" else "支持导入宝宝萌照或任意本地图片",
                    color = WarmColors.MutedTaupe,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (isSelected) Color.White else WarmColors.SoftPeachSurface,
                modifier = Modifier.clickable(onClick = onPickClick)
            ) {
                Text(
                    text = if (hasCustomPhoto) "更换" else "选图",
                    color = WarmColors.PeachPrimaryDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            if (isSelected) {
                Spacer(Modifier.width(8.dp))
                SelectionIndicator(selected = true)
            }
        }
    }
}

@Composable
private fun BuiltinBackgroundListRow(
    preset: BuiltinBackground,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) WarmColors.SoftPeachSurface else Color.White,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) WarmColors.SelectedBorder else WarmColors.WarmDivider
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(preset.drawableRes),
                contentDescription = preset.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .border(
                        width = if (isSelected) 1.5.dp else 0.8.dp,
                        color = if (isSelected) WarmColors.SelectedBorder else WarmColors.WarmDivider,
                        shape = RoundedCornerShape(11.dp)
                    )
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = preset.label,
                        color = if (isSelected) WarmColors.PeachPrimaryDark else WarmColors.CocoaText,
                        fontSize = 14.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (preset.defaultOverlayDark) {
                        Text(
                            text = "夜色",
                            color = Color(0xFFFFFDF8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .background(Color(0xFF3A4B6C), RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = preset.subtitle,
                    color = WarmColors.MutedTaupe,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            // Recommended text color swatch dot
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color(preset.recommendedTextColor))
                    .border(1.dp, WarmColors.WarmDivider, CircleShape)
            )

            Spacer(Modifier.width(10.dp))

            SelectionIndicator(selected = isSelected)
        }
    }
}

@Composable
private fun SelectionIndicator(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) WarmColors.PeachPrimary else Color.Transparent)
            .border(
                width = if (selected) 0.dp else 1.5.dp,
                color = if (selected) Color.Transparent else WarmColors.WarmDivider,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "已选中",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

private fun decodeThumbnail(path: String, maxSizePx: Int): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxSizePx * 2 || bounds.outHeight / sampleSize > maxSizePx * 2) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        BitmapFactory.decodeFile(path, opts)
    }.getOrNull()
}
