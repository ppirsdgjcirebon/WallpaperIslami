package com.wallpaperislami.app

import android.app.WallpaperManager
import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint

object WallpaperRenderer {

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }

    fun renderBitmap(
        context: Context,
        quote: QuoteItem,
        theme: WallTheme,
        city: CitySchedule,
        isEnglish: Boolean,
        useTimeTint: Boolean,
        width: Int = 1080,
        height: Int = 1920
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val timePalette = QuoteData.getTimePalette(city.tzId)

        val accent = if (useTimeTint) timePalette.accentColor else theme.accentColor
        val topC = if (useTimeTint) timePalette.topColor else theme.topColor
        val midC = if (useTimeTint) timePalette.midColor else theme.midColor
        val botC = if (useTimeTint) timePalette.bottomColor else theme.bottomColor

        // 1. Background: Full HD Mosque photo or gradient
        if (theme.drawableRes != null) {
            val raw = BitmapFactory.decodeResource(context.resources, theme.drawableRes)
            if (raw != null) {
                val srcRatio = raw.width.toFloat() / raw.height.toFloat()
                val dstRatio = width.toFloat() / height.toFloat()
                val srcRect = if (srcRatio > dstRatio) {
                    val cropW = (raw.height * dstRatio).toInt()
                    val x = (raw.width - cropW) / 2
                    Rect(x, 0, x + cropW, raw.height)
                } else {
                    val cropH = (raw.width / dstRatio).toInt()
                    val y = (raw.height - cropH) / 2
                    Rect(0, y, raw.width, y + cropH)
                }
                canvas.drawBitmap(raw, srcRect, Rect(0, 0, width, height), Paint(Paint.FILTER_BITMAP_FLAG))
                raw.recycle()
            }
            // Atmospheric time-of-day gradient scrim so mosque shines AND text stays super readable
            val scrimAlpha = if (useTimeTint) timePalette.scrimAlpha else 128
            val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    intArrayOf(
                        withAlpha(topC, scrimAlpha + 20),
                        withAlpha(midC, (scrimAlpha - 35).coerceAtLeast(60)),
                        withAlpha(botC, (scrimAlpha + 55).coerceAtMost(220))
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, width * 0.25f, height.toFloat(),
                    intArrayOf(topC, midC, botC),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        }

        // Subtle outer border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = accent
            alpha = 60
        }
        canvas.drawRect(52f, 52f, width - 52f, height - 52f, borderPaint)

        // Reserved top ~31% for Android Lock Screen Clock
        val clockZoneBottom = height * 0.31f
        val sepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            alpha = 85
            strokeWidth = 2f
        }
        canvas.drawLine(width * 0.24f, clockZoneBottom, width * 0.76f, clockZoneBottom, sepPaint)

        val labelText = if (isEnglish) quote.labelEn else quote.labelId
        val transText = if (isEnglish) quote.translationEn else quote.translationId
        val srcText = if (isEnglish) quote.sourceEn else quote.sourceId

        val textWidth = width - 200
        val cardLeft = 72f
        val cardRight = width - 72f

        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val pillW = badgePaint.measureText(labelText) + 70f
        val pillH = 54f

        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = 62f
            typeface = Typeface.DEFAULT
        }
        val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = 37f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val arLayout = buildLayout(quote.arabic, arabicPaint, textWidth)
        val trLayout = buildLayout("“$transText”", transPaint, textWidth)

        val innerPadV = 48f
        val contentH = pillH + 40f + arLayout.height + 46f + trLayout.height + 56f
        val cardH = contentH + innerPadV * 2f

        val footerTop = height - 185f
        val availableH = footerTop - (clockZoneBottom + 36f)
        val cardTop = clockZoneBottom + 36f + ((availableH - cardH) / 2f).coerceAtLeast(16f)

        // Frosted dark translucent panel behind quote when using mosque photo
        if (theme.drawableRes != null) {
            val cardRect = RectF(cardLeft, cardTop, cardRight, cardTop + cardH)
            val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(botC, 148)
            }
            val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = withAlpha(accent, 95)
            }
            canvas.drawRoundRect(cardRect, 40f, 40f, cardFill)
            canvas.drawRoundRect(cardRect, 40f, 40f, cardStroke)
        }

        var y = cardTop + innerPadV

        // Category pill badge
        val pillRect = RectF((width - pillW) / 2f, y, (width + pillW) / 2f, y + pillH)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            alpha = 40
        }
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = accent
            alpha = 120
        }
        canvas.drawRoundRect(pillRect, 27f, 27f, pillBg)
        canvas.drawRoundRect(pillRect, 27f, 27f, pillStroke)
        canvas.drawText(labelText, width / 2f, y + 36f, badgePaint)
        y += pillH + 40f

        // Arabic
        canvas.save()
        canvas.translate((width - textWidth) / 2f, y)
        arLayout.draw(canvas)
        canvas.restore()
        y += arLayout.height + 22f

        // Divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            alpha = 185
            strokeWidth = 3f
        }
        canvas.drawLine(width / 2f - 105f, y, width / 2f - 18f, y, divPaint)
        canvas.drawLine(width / 2f + 18f, y, width / 2f + 105f, y, divPaint)
        canvas.drawCircle(width / 2f, y, 5.5f, divPaint)
        y += 28f

        // Translation
        canvas.save()
        canvas.translate((width - textWidth) / 2f, y)
        trLayout.draw(canvas)
        canvas.restore()
        y += trLayout.height + 38f

        // Source
        canvas.drawText(srcText, width / 2f, y, srcPaint)

        // Footer Prayer Times
        val footerCityPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            alpha = 230
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            alpha = 225
            textSize = 25f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val timeLabel = if (useTimeTint) {
            " • ${if (isEnglish) timePalette.labelEn else timePalette.labelId}"
        } else ""
        canvas.drawText("${city.name} (${city.tzLabel})$timeLabel", width / 2f, height - 138f, footerCityPaint)
        canvas.drawText(PrayerTimeHelper.prayerRowString(city, isEnglish), width / 2f, height - 98f, footerPaint)

        return bitmap
    }

    private fun buildLayout(text: CharSequence, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(12f, 1.15f)
            .build()
    }

    fun applyLockScreenWallpaper(
        context: Context,
        quote: QuoteItem,
        theme: WallTheme,
        city: CitySchedule,
        isEnglish: Boolean,
        useTimeTint: Boolean
    ): Boolean {
        return try {
            val wm = WallpaperManager.getInstance(context)
            val bmp = renderBitmap(context, quote, theme, city, isEnglish, useTimeTint)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_LOCK)
            } else {
                wm.setBitmap(bmp)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun saveToGallery(
        context: Context,
        quote: QuoteItem,
        theme: WallTheme,
        city: CitySchedule,
        isEnglish: Boolean,
        useTimeTint: Boolean,
        landscape: Boolean = false
    ): Boolean {
        return try {
            val w = if (landscape) 1920 else 1080
            val h = if (landscape) 1080 else 1920
            val bmp = renderBitmap(context, quote, theme, city, isEnglish, useTimeTint, width = w, height = h)
            val fileName = "WallpaperIslami_${theme.id}_${quote.id}_${System.currentTimeMillis()}.jpg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/WallpaperIslami")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}