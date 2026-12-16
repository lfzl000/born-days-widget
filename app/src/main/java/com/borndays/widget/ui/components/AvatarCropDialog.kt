package com.borndays.widget.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.borndays.widget.domain.AvatarCropMath
import com.borndays.widget.ui.theme.WarmColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

@Composable
fun AvatarCropDialog(
    imagePath: String,
    initialScale: Float,
    initialOffsetX: Float,
    initialOffsetY: Float,
    onDismiss: () -> Unit,
    onConfirm: (scale: Float, offsetX: Float, offsetY: Float) -> Unit
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = imagePath) {
        value = withContext(Dispatchers.IO) {
            val file = File(imagePath)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        }
    }

    var scale by remember(imagePath) {
        mutableFloatStateOf(initialScale.coerceIn(AvatarCropMath.MIN_SCALE, AvatarCropMath.MAX_SCALE))
    }
    var offsetX by remember(imagePath) { mutableFloatStateOf(initialOffsetX) }
    var offsetY by remember(imagePath) { mutableFloatStateOf(initialOffsetY) }
    var viewportSizePx by remember { mutableStateOf(0f) }

    // Circle occupies 82% of the square canvas so users can see surrounding photo context clearly
    val circleFraction = 0.82f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = WarmColors.CreamCanvas,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "编辑圆形头像",
                            color = WarmColors.CocoaText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "拖动调整位置 · 双指或滑块调节大小",
                            color = WarmColors.MutedTaupe,
                            fontSize = 12.sp
                        )
                    }
                    TextButton(
                        onClick = {
                            scale = 1.0f
                            offsetX = 0.0f
                            offsetY = 0.0f
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "重置",
                            tint = WarmColors.PeachPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text("重置", color = WarmColors.PeachPrimaryDark, fontSize = 13.sp)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Interactive circular cropper canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1D1816))
                        .onSizeChanged { size ->
                            viewportSizePx = minOf(size.width, size.height).toFloat()
                        }
                        .pointerInput(bitmap, viewportSizePx) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val bmp = bitmap ?: return@detectTransformGestures
                                val diameter = (viewportSizePx * circleFraction).coerceAtLeast(1f)
                                val newScale = (scale * zoom).coerceIn(
                                    AvatarCropMath.MIN_SCALE,
                                    AvatarCropMath.MAX_SCALE
                                )
                                val rawX = offsetX + pan.x / diameter
                                val rawY = offsetY + pan.y / diameter
                                val (clampedX, clampedY) = AvatarCropMath.clampOffset(
                                    bmp.width,
                                    bmp.height,
                                    newScale,
                                    rawX,
                                    rawY
                                )
                                scale = newScale
                                offsetX = clampedX
                                offsetY = clampedY
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = bitmap
                    if (bmp != null) {
                        val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val diameter = minOf(size.width, size.height) * circleFraction
                            val radius = diameter / 2f

                            val drawRect = AvatarCropMath.computeDrawRect(
                                srcWidth = bmp.width,
                                srcHeight = bmp.height,
                                centerX = cx,
                                centerY = cy,
                                circleDiameter = diameter,
                                scale = scale,
                                offsetX = offsetX,
                                offsetY = offsetY
                            )

                            drawImage(
                                image = imageBitmap,
                                dstOffset = IntOffset(
                                    drawRect.left.roundToInt(),
                                    drawRect.top.roundToInt()
                                ),
                                dstSize = IntSize(
                                    (drawRect.right - drawRect.left).roundToInt().coerceAtLeast(1),
                                    (drawRect.bottom - drawRect.top).roundToInt().coerceAtLeast(1)
                                )
                            )

                            // Dim area outside the circular avatar cutout
                            val scrimPath = Path().apply {
                                fillType = PathFillType.EvenOdd
                                addRect(Rect(0f, 0f, size.width, size.height))
                                addOval(
                                    Rect(
                                        left = cx - radius,
                                        top = cy - radius,
                                        right = cx + radius,
                                        bottom = cy + radius
                                    )
                                )
                            }
                            drawPath(scrimPath, color = Color(0x9E16110F))

                            // Subtle guide crosshair inside circle
                            val guideColor = Color(0x38FFFBF5)
                            drawLine(
                                color = guideColor,
                                start = Offset(cx - radius * 0.25f, cy),
                                end = Offset(cx + radius * 0.25f, cy),
                                strokeWidth = 1.5f
                            )
                            drawLine(
                                color = guideColor,
                                start = Offset(cx, cy - radius * 0.25f),
                                end = Offset(cx, cy + radius * 0.25f),
                                strokeWidth = 1.5f
                            )

                            // Warm cream circular halo border matching the desktop widget
                            drawCircle(
                                color = Color(0xF5FFFBF5),
                                radius = radius,
                                center = Offset(cx, cy),
                                style = Stroke(width = 6f)
                            )
                        }
                    } else {
                        Text(
                            text = "正在加载图片…",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Zoom slider for effortless one-handed precision
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomOut,
                        contentDescription = "缩小",
                        tint = WarmColors.MutedTaupe,
                        modifier = Modifier.size(20.dp)
                    )
                    Slider(
                        value = scale,
                        onValueChange = { newScale ->
                            scale = newScale
                            bitmap?.let { bmp ->
                                val (cx, cy) = AvatarCropMath.clampOffset(
                                    bmp.width,
                                    bmp.height,
                                    newScale,
                                    offsetX,
                                    offsetY
                                )
                                offsetX = cx
                                offsetY = cy
                            }
                        },
                        valueRange = AvatarCropMath.MIN_SCALE..AvatarCropMath.MAX_SCALE,
                        colors = SliderDefaults.colors(
                            thumbColor = WarmColors.PeachPrimary,
                            activeTrackColor = WarmColors.PeachPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = "放大",
                        tint = WarmColors.PeachPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = String.format("%.1f×", scale),
                        color = WarmColors.CocoaText,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", color = WarmColors.MutedTaupe)
                    }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = {
                            val bmp = bitmap
                            if (bmp != null) {
                                val (cx, cy) = AvatarCropMath.clampOffset(
                                    bmp.width,
                                    bmp.height,
                                    scale,
                                    offsetX,
                                    offsetY
                                )
                                onConfirm(scale, cx, cy)
                            } else {
                                onConfirm(scale, offsetX, offsetY)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmColors.PeachPrimary)
                    ) {
                        Text("完成裁剪", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
