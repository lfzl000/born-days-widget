package com.borndays.widget.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.borndays.widget.domain.BirthDateCalculator
import com.borndays.widget.model.WidgetConfig
import com.borndays.widget.model.WidgetSizeClass
import com.borndays.widget.widget.WidgetBitmapRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun WidgetLivePreview(
    config: WidgetConfig,
    sizeClass: WidgetSizeClass,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val metrics = BirthDateCalculator.calculate(
        birthDate = config.parsedBirthDate(),
        inclusiveFirstDay = config.inclusiveFirstDay,
        useLunarBirthday = config.useLunarBirthday
    )

    val cardWidth: Dp = when (sizeClass) {
        WidgetSizeClass.SIZE_1X1 -> 92.dp
        WidgetSizeClass.SIZE_2X1 -> 196.dp
        WidgetSizeClass.SIZE_1X2 -> 98.dp
        WidgetSizeClass.SIZE_2X2 -> 186.dp
    }
    val cardHeight: Dp = when (sizeClass) {
        WidgetSizeClass.SIZE_1X1 -> 92.dp
        WidgetSizeClass.SIZE_2X1 -> 96.dp
        WidgetSizeClass.SIZE_1X2 -> 196.dp
        WidgetSizeClass.SIZE_2X2 -> 186.dp
    }

    val renderedBg by produceState<Bitmap?>(
        initialValue = null,
        key1 = config,
        key2 = sizeClass
    ) {
        value = withContext(Dispatchers.Default) {
            WidgetBitmapRenderer.renderBackgroundBitmap(context, config, sizeClass)
        }
    }

    val avatarBitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = config.avatarPath,
        key2 = config.showAvatar,
        key3 = Triple(config.avatarScale, config.avatarOffsetX, config.avatarOffsetY)
    ) {
        value = if (config.showAvatar) {
            withContext(Dispatchers.Default) {
                WidgetBitmapRenderer.renderCircularAvatar(context, config, 144)
            }
        } else {
            null
        }
    }

    val primaryColor = Color(config.textColor)
    val secondaryColor = primaryColor.copy(alpha = 0.78f)
    val isLightText = WidgetBitmapRenderer.isColorLight(config.textColor)
    val pillBgColor = if (isLightText) Color(0x66261B18) else Color(0xCCFFFBF5)
    val displayName = config.name.ifBlank { "小宝贝" }
    val daysStr = metrics.daysCount.toString()

    Box(
        modifier = modifier
            .size(width = cardWidth, height = cardHeight)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(22.dp), ambientColor = Color(0x337A4B2E))
    ) {
        renderedBg?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }

        when (sizeClass) {
            WidgetSizeClass.SIZE_1X1 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (config.showAvatar && avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap!!.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(config.avatarSizePreset.dp1x1.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = daysStr,
                            color = primaryColor,
                            fontSize = if (daysStr.length >= 5) 13.sp else if (daysStr.length == 4) 15.sp else 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "天",
                            color = primaryColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 1.dp, bottom = 1.dp)
                        )
                    }
                    Text(
                        text = displayName,
                        color = primaryColor,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            WidgetSizeClass.SIZE_2X1 -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (config.showAvatar && avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap!!.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(config.avatarSizePreset.dp2x1.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = displayName,
                            color = primaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = metrics.prefixLabelCompact,
                                color = secondaryColor,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)
                            )
                            Text(
                                text = daysStr,
                                color = primaryColor,
                                fontSize = if (daysStr.length >= 5) 18.sp else if (daysStr.length == 4) 21.sp else 23.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "天",
                                color = primaryColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
                            )
                        }
                        val sub = metrics.buildSubtitle(config.subtitleMode, compact = true)
                        if (sub.isNotBlank()) {
                            Text(
                                text = sub,
                                color = secondaryColor,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            WidgetSizeClass.SIZE_1X2 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (config.showAvatar && avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap!!.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(config.avatarSizePreset.dp1x2.dp)
                        )
                        Spacer(Modifier.height(5.dp))
                    }
                    Text(
                        text = displayName,
                        color = primaryColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (metrics.isFuture) "还有" else "已出生",
                        color = secondaryColor,
                        fontSize = 9.5.sp
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = daysStr,
                            color = primaryColor,
                            fontSize = if (daysStr.length >= 5) 16.sp else if (daysStr.length == 4) 19.sp else 22.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "天",
                            color = primaryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 1.dp, bottom = 2.dp)
                        )
                    }
                    val sub = metrics.buildSubtitle(config.subtitleMode, compact = true)
                    if (sub.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = sub,
                            color = primaryColor,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .background(pillBgColor, RoundedCornerShape(99.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            WidgetSizeClass.SIZE_2X2 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (config.showAvatar && avatarBitmap != null) {
                            Image(
                                bitmap = avatarBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.size(config.avatarSizePreset.dp2x2.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                color = primaryColor,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = metrics.widgetHeaderBirthText,
                                color = secondaryColor,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = metrics.prefixLabel2x2,
                            color = secondaryColor,
                            fontSize = 10.sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = daysStr,
                                color = primaryColor,
                                fontSize = if (daysStr.length >= 5) 26.sp else if (daysStr.length == 4) 30.sp else 34.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "天",
                                color = primaryColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 3.dp, bottom = 4.dp)
                            )
                        }
                    }

                    val sub = metrics.buildSubtitle(config.subtitleMode, compact = false)
                    if (sub.isNotBlank()) {
                        Text(
                            text = sub,
                            color = primaryColor,
                            fontSize = if (sub.length > 13) 8.5.sp else 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(pillBgColor, RoundedCornerShape(99.dp))
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
