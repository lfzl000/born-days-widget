package com.borndays.widget.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.content.ContextCompat
import com.borndays.widget.R
import com.borndays.widget.domain.AvatarCropMath
import com.borndays.widget.model.WidgetConfig
import com.borndays.widget.model.WidgetSizeClass
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

object WidgetBitmapRenderer {

    /**
     * Renders the widget background bitmap with exact aspect-ratio center-crop,
     * optional StackBlur, optional dark/light scrim overlay, optional soft text backdrop,
     * and smooth anti-aliased rounded corners.
     */
    fun renderBackgroundBitmap(
        context: Context,
        config: WidgetConfig,
        sizeClass: WidgetSizeClass
    ): Bitmap {
        val targetW = sizeClass.renderWidthPx
        val targetH = sizeClass.renderHeightPx

        val source = loadBackgroundSource(context, config)
        val cropped = if (source != null) {
            val c = centerCropBitmap(source, targetW, targetH)
            if (c !== source) source.recycle()
            c
        } else {
            Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888).apply {
                Canvas(this).drawColor(0xFFFFF4E8.toInt())
            }
        }

        // Apply StackBlur if requested (blur on 1/2 scale then upscale for silky speed)
        val blurred = if (config.blurRadius > 0) {
            val downW = (targetW / 2).coerceAtLeast(32)
            val downH = (targetH / 2).coerceAtLeast(32)
            val small = Bitmap.createScaledBitmap(cropped, downW, downH, true)
            cropped.recycle()
            val blurredSmall = stackBlur(small, config.blurRadius.coerceIn(1, 25))
            val up = Bitmap.createScaledBitmap(blurredSmall, targetW, targetH, true)
            if (up !== blurredSmall) blurredSmall.recycle()
            up
        } else {
            cropped
        }

        // Draw scrim overlay & soft backdrop onto mutable canvas
        val mutable = if (blurred.isMutable && blurred.config == Bitmap.Config.ARGB_8888) {
            blurred
        } else {
            blurred.copy(Bitmap.Config.ARGB_8888, true).also { blurred.recycle() }
        }

        val canvas = Canvas(mutable)

        if (config.softTextBackdrop) {
            val isLightText = isColorLight(config.textColor)
            val centerColor = if (isLightText) Color.argb(90, 26, 18, 15) else Color.argb(120, 255, 251, 245)
            val edgeColor = Color.TRANSPARENT
            val gradientPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    targetW / 2f,
                    targetH / 2f,
                    maxOf(targetW, targetH) * 0.62f,
                    centerColor,
                    edgeColor,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, targetW.toFloat(), targetH.toFloat(), gradientPaint)
        }

        val clampedAlpha = config.overlayAlpha.coerceIn(0f, 0.7f)
        if (clampedAlpha > 0.005f) {
            val alphaInt = (clampedAlpha * 255f).roundToInt().coerceIn(0, 180)
            val overlayColor = if (config.overlayIsDark) {
                Color.argb(alphaInt, 24, 17, 14)
            } else {
                Color.argb(alphaInt, 255, 251, 245)
            }
            canvas.drawColor(overlayColor)
        }

        // Clip smoothly to rounded card corners
        val rounded = clipRoundedRect(mutable, sizeClass.cornerRadiusPx)
        mutable.recycle()
        return rounded
    }

    /**
     * Renders a circular avatar with a warm creamy-white border halo and subtle outer shadow,
     * honoring the user's non-destructive zoom & pan crop parameters.
     */
    fun renderCircularAvatar(
        context: Context,
        config: WidgetConfig,
        sizePx: Int = 128
    ): Bitmap {
        val hasCustomAvatar = !config.avatarPath.isNullOrBlank() && File(config.avatarPath).exists()
        val raw = loadAvatarSource(context, config.avatarPath, sizePx)

        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val center = sizePx / 2f
        val borderWidth = (sizePx * 0.055f).coerceAtLeast(3f)
        val shadowPadding = (sizePx * 0.03f).coerceAtLeast(2f)
        val outerRadius = center - shadowPadding
        val innerRadius = outerRadius - borderWidth
        val innerDiameter = innerRadius * 2f

        // Subtle soft shadow ring
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(38, 60, 35, 20)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(center, center + shadowPadding * 0.4f, outerRadius, shadowPaint)

        // Creamy white halo border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(242, 255, 252, 248)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(center, center, outerRadius, borderPaint)

        // Circular clipped photo using exact AvatarCropMath coordinates
        val photoLayer = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val photoCanvas = Canvas(photoLayer)
        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        photoCanvas.drawCircle(center, center, innerRadius, maskPaint)

        val xferPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }

        val scale = if (hasCustomAvatar) config.avatarScale else 1.0f
        val offsetX = if (hasCustomAvatar) config.avatarOffsetX else 0.0f
        val offsetY = if (hasCustomAvatar) config.avatarOffsetY else 0.0f
        val drawRect = AvatarCropMath.computeDrawRect(
            srcWidth = raw.width,
            srcHeight = raw.height,
            centerX = center,
            centerY = center,
            circleDiameter = innerDiameter,
            scale = scale,
            offsetX = offsetX,
            offsetY = offsetY
        )
        val dstRect = RectF(drawRect.left, drawRect.top, drawRect.right, drawRect.bottom)
        photoCanvas.drawBitmap(raw, null, dstRect, xferPaint)
        raw.recycle()

        canvas.drawBitmap(photoLayer, 0f, 0f, null)
        photoLayer.recycle()
        return output
    }

    fun isColorLight(color: Int): Boolean {
        val r = Color.red(color) / 255.0
        val g = Color.green(color) / 255.0
        val b = Color.blue(color) / 255.0
        val luminance = 0.299 * r + 0.587 * g + 0.114 * b
        return luminance > 0.62
    }

    private fun loadBackgroundSource(context: Context, config: WidgetConfig): Bitmap? {
        if (config.useCustomBackground && !config.customBackgroundPath.isNullOrBlank()) {
            val file = File(config.customBackgroundPath)
            if (file.exists()) {
                val decoded = BitmapFactory.decodeFile(file.absolutePath)
                if (decoded != null) return decoded
            }
        }
        val resId = config.builtinBackground().drawableRes
        return BitmapFactory.decodeResource(context.resources, resId)
    }

    private fun loadAvatarSource(context: Context, avatarPath: String?, fallbackSize: Int): Bitmap {
        if (!avatarPath.isNullOrBlank()) {
            val file = File(avatarPath)
            if (file.exists()) {
                val decoded = BitmapFactory.decodeFile(file.absolutePath)
                if (decoded != null) return decoded
            }
        }
        // Render cute vector bear default avatar
        val drawable = ContextCompat.getDrawable(context, R.drawable.ic_default_avatar_baby)
        val bmp = Bitmap.createBitmap(fallbackSize, fallbackSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable?.setBounds(0, 0, fallbackSize, fallbackSize)
        drawable?.draw(canvas)
        return bmp
    }

    private fun centerCropBitmap(src: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val srcW = src.width
        val srcH = src.height
        val targetRatio = targetW.toFloat() / targetH.toFloat()
        val srcRatio = srcW.toFloat() / srcH.toFloat()

        val srcRect = if (srcRatio > targetRatio) {
            val newW = (srcH * targetRatio).roundToInt().coerceAtMost(srcW)
            val left = (srcW - newW) / 2
            Rect(left, 0, left + newW, srcH)
        } else {
            val newH = (srcW / targetRatio).roundToInt().coerceAtMost(srcH)
            val top = (srcH - newH) / 2
            Rect(0, top, srcW, top + newH)
        }

        val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(src, srcRect, Rect(0, 0, targetW, targetH), paint)
        return out
    }

    private fun clipRoundedRect(src: Bitmap, radiusPx: Float): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val rect = RectF(0f, 0f, src.width.toFloat(), src.height.toFloat())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(src, 0f, 0f, paint)
        return out
    }

    /**
     * Fast pure-Kotlin StackBlur algorithm (API-independent, works cleanly on Android 8–16).
     */
    private fun stackBlur(sentBitmap: Bitmap, radius: Int): Bitmap {
        val bitmap = if (sentBitmap.isMutable && sentBitmap.config == Bitmap.Config.ARGB_8888) {
            sentBitmap
        } else {
            sentBitmap.copy(Bitmap.Config.ARGB_8888, true).also { sentBitmap.recycle() }
        }
        if (radius < 1) return bitmap

        val w = bitmap.width
        val h = bitmap.height
        val pix = IntArray(w * h)
        bitmap.getPixels(pix, 0, w, 0, 0, w, h)

        val wm = w - 1
        val hm = h - 1
        val wh = w * h
        val div = radius + radius + 1

        val r = IntArray(wh)
        val g = IntArray(wh)
        val b = IntArray(wh)
        var rsum: Int
        var gsum: Int
        var bsum: Int
        var x: Int
        var y: Int
        var i: Int
        var p: Int
        var yp: Int
        var yi: Int
        var yw: Int
        val vmin = IntArray(maxOf(w, h))

        var divsum = (div + 1) shr 1
        divsum *= divsum
        val dv = IntArray(256 * divsum)
        for (idx in dv.indices) {
            dv[idx] = idx / divsum
        }

        yi = 0
        yw = 0

        val stack = Array(div) { IntArray(3) }
        var stackpointer: Int
        var stackstart: Int
        var sir: IntArray
        var rbs: Int
        val r1 = radius + 1
        var routsum: Int
        var goutsum: Int
        var boutsum: Int
        var rinsum: Int
        var ginsum: Int
        var binsum: Int

        y = 0
        while (y < h) {
            rinsum = 0; ginsum = 0; binsum = 0
            routsum = 0; goutsum = 0; boutsum = 0
            rsum = 0; gsum = 0; bsum = 0
            i = -radius
            while (i <= radius) {
                p = pix[yi + minOf(wm, maxOf(i, 0))]
                sir = stack[i + radius]
                sir[0] = (p and 0xff0000) shr 16
                sir[1] = (p and 0x00ff00) shr 8
                sir[2] = p and 0x0000ff
                rbs = r1 - abs(i)
                rsum += sir[0] * rbs
                gsum += sir[1] * rbs
                bsum += sir[2] * rbs
                if (i > 0) {
                    rinsum += sir[0]
                    ginsum += sir[1]
                    binsum += sir[2]
                } else {
                    routsum += sir[0]
                    goutsum += sir[1]
                    boutsum += sir[2]
                }
                i++
            }
            stackpointer = radius

            x = 0
            while (x < w) {
                r[yi] = dv[rsum]
                g[yi] = dv[gsum]
                b[yi] = dv[bsum]

                rsum -= routsum
                gsum -= goutsum
                bsum -= boutsum

                stackstart = stackpointer - radius + div
                sir = stack[stackstart % div]

                routsum -= sir[0]
                goutsum -= sir[1]
                boutsum -= sir[2]

                if (y == 0) {
                    vmin[x] = minOf(x + radius + 1, wm)
                }
                p = pix[yw + vmin[x]]

                sir[0] = (p and 0xff0000) shr 16
                sir[1] = (p and 0x00ff00) shr 8
                sir[2] = p and 0x0000ff

                rinsum += sir[0]
                ginsum += sir[1]
                binsum += sir[2]

                rsum += rinsum
                gsum += ginsum
                bsum += binsum

                stackpointer = (stackpointer + 1) % div
                sir = stack[stackpointer % div]

                routsum += sir[0]
                goutsum += sir[1]
                boutsum += sir[2]

                rinsum -= sir[0]
                ginsum -= sir[1]
                binsum -= sir[2]

                yi++
                x++
            }
            yw += w
            y++
        }

        x = 0
        while (x < w) {
            rinsum = 0; ginsum = 0; binsum = 0
            routsum = 0; goutsum = 0; boutsum = 0
            rsum = 0; gsum = 0; bsum = 0
            yp = -radius * w
            i = -radius
            while (i <= radius) {
                yi = maxOf(0, yp) + x
                sir = stack[i + radius]
                sir[0] = r[yi]
                sir[1] = g[yi]
                sir[2] = b[yi]
                rbs = r1 - abs(i)
                rsum += r[yi] * rbs
                gsum += g[yi] * rbs
                bsum += b[yi] * rbs
                if (i > 0) {
                    rinsum += sir[0]
                    ginsum += sir[1]
                    binsum += sir[2]
                } else {
                    routsum += sir[0]
                    goutsum += sir[1]
                    boutsum += sir[2]
                }
                if (i < hm) {
                    yp += w
                }
                i++
            }
            yi = x
            stackpointer = radius
            y = 0
            while (y < h) {
                pix[yi] = (-0x1000000 and pix[yi]) or (dv[rsum] shl 16) or (dv[gsum] shl 8) or dv[bsum]

                rsum -= routsum
                gsum -= goutsum
                bsum -= boutsum

                stackstart = stackpointer - radius + div
                sir = stack[stackstart % div]

                routsum -= sir[0]
                goutsum -= sir[1]
                boutsum -= sir[2]

                if (x == 0) {
                    vmin[y] = minOf(y + r1, hm) * w
                }
                p = x + vmin[y]

                sir[0] = r[p]
                sir[1] = g[p]
                sir[2] = b[p]

                rinsum += sir[0]
                ginsum += sir[1]
                binsum += sir[2]

                rsum += rinsum
                gsum += ginsum
                bsum += binsum

                stackpointer = (stackpointer + 1) % div
                sir = stack[stackpointer]

                routsum += sir[0]
                goutsum += sir[1]
                boutsum += sir[2]

                rinsum -= sir[0]
                ginsum -= sir[1]
                binsum -= sir[2]

                yi += w
                y++
            }
            x++
        }

        bitmap.setPixels(pix, 0, w, 0, 0, w, h)
        return bitmap
    }
}
