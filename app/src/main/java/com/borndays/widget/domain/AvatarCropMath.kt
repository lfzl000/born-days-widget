package com.borndays.widget.domain

data class AvatarDrawRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val clampedOffsetX: Float,
    val clampedOffsetY: Float
)

/**
 * Resolution-independent crop math shared identically by the Compose circular crop editor
 * and Android Canvas WidgetBitmapRenderer so preview and desktop widget match pixel-for-pixel.
 */
object AvatarCropMath {
    const val MIN_SCALE = 1.0f
    const val MAX_SCALE = 4.0f

    fun maxNormalizedPan(srcWidth: Int, srcHeight: Int, scale: Float): Pair<Float, Float> {
        val safeW = srcWidth.coerceAtLeast(1).toFloat()
        val safeH = srcHeight.coerceAtLeast(1).toFloat()
        val safeScale = scale.coerceIn(MIN_SCALE, MAX_SCALE)
        val minSide = minOf(safeW, safeH)
        val aspectW = safeW / minSide
        val aspectH = safeH / minSide
        val maxX = ((aspectW * safeScale) - 1f).coerceAtLeast(0f) / 2f
        val maxY = ((aspectH * safeScale) - 1f).coerceAtLeast(0f) / 2f
        return maxX to maxY
    }

    fun clampOffset(
        srcWidth: Int,
        srcHeight: Int,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ): Pair<Float, Float> {
        val (maxX, maxY) = maxNormalizedPan(srcWidth, srcHeight, scale)
        return offsetX.coerceIn(-maxX, maxX) to offsetY.coerceIn(-maxY, maxY)
    }

    fun computeDrawRect(
        srcWidth: Int,
        srcHeight: Int,
        centerX: Float,
        centerY: Float,
        circleDiameter: Float,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ): AvatarDrawRect {
        val safeW = srcWidth.coerceAtLeast(1).toFloat()
        val safeH = srcHeight.coerceAtLeast(1).toFloat()
        val safeScale = scale.coerceIn(MIN_SCALE, MAX_SCALE)
        val minSide = minOf(safeW, safeH)
        val drawW = circleDiameter * (safeW / minSide) * safeScale
        val drawH = circleDiameter * (safeH / minSide) * safeScale

        val (clampedX, clampedY) = clampOffset(srcWidth, srcHeight, safeScale, offsetX, offsetY)
        val imgCenterX = centerX + clampedX * circleDiameter
        val imgCenterY = centerY + clampedY * circleDiameter

        return AvatarDrawRect(
            left = imgCenterX - drawW / 2f,
            top = imgCenterY - drawH / 2f,
            right = imgCenterX + drawW / 2f,
            bottom = imgCenterY + drawH / 2f,
            clampedOffsetX = clampedX,
            clampedOffsetY = clampedY
        )
    }
}
