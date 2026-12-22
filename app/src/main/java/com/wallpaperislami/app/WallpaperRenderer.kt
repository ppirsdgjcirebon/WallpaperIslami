package com.wallpaperislami.app

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint

object WallpaperRenderer {

    fun renderBitmap(
        quote: QuoteItem,
        theme: WallTheme,
        city: CitySchedule,
        width: Int = 1080,
        height: Int = 1920
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width * 0.25f, height.toFloat(),
                intArrayOf(theme.topColor, theme.midColor, theme.bottomColor),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle frame border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = theme.accentColor
            alpha = 52
        }
        canvas.drawRect(56f, 56f, width - 56f, height - 56f, borderPaint)

        val textWidth = width - 190

        // Pill badge
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val pillW = badgePaint.measureText(quote.label) + 72f
        val pillH = 60f

        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = 68f
            typeface = Typeface.DEFAULT
        }
        val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val arLayout = buildLayout(quote.arabic, arabicPaint, textWidth)
        val trLayout = buildLayout("“${quote.translation}”", transPaint, textWidth)

        val totalH = pillH + 54f + arLayout.height + 52f + trLayout.height + 70f
        var y = (height - totalH) / 2f + 40f

        // Draw badge
        val pillRect = RectF((width - pillW) / 2f, y, (width + pillW) / 2f, y + pillH)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 38
        }
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = theme.accentColor
            alpha = 110
        }
        canvas.drawRoundRect(pillRect, 30f, 30f, pillBg)
        canvas.drawRoundRect(pillRect, 30f, 30f, pillStroke)
        canvas.drawText(quote.label, width / 2f, y + 40f, badgePaint)
        y += pillH + 54f

        // Draw Arabic
        canvas.save()
        canvas.translate((width - textWidth) / 2f, y)
        arLayout.draw(canvas)
        canvas.restore()
        y += arLayout.height + 26f

        // Accent divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 175
            strokeWidth = 3f
        }
        canvas.drawLine(width / 2f - 110f, y, width / 2f - 20f, y, divPaint)
        canvas.drawLine(width / 2f + 20f, y, width / 2f + 110f, y, divPaint)
        canvas.drawCircle(width / 2f, y, 6f, divPaint)
        y += 32f

        // Draw Translation
        canvas.save()
        canvas.translate((width - textWidth) / 2f, y)
        trLayout.draw(canvas)
        canvas.restore()
        y += trLayout.height + 44f

        // Source
        canvas.drawText(quote.source, width / 2f, y, srcPaint)

        // Footer Prayer Times
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            alpha = 200
            textSize = 25f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val prayerLine = "${city.name} (${city.tzLabel})  •  Subuh ${city.subuh}  |  Dzuhur ${city.dzuhur}  |  Ashar ${city.ashar}  |  Maghrib ${city.maghrib}  |  Isya ${city.isya}"
        canvas.drawText(prayerLine, width / 2f, height - 118f, footerPaint)

        return bitmap
    }

    private fun buildLayout(text: CharSequence, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(12f, 1.15f)
            .build()
    }

    fun applyLockScreenWallpaper(context: Context, quote: QuoteItem, theme: WallTheme, city: CitySchedule): Boolean {
        return try {
            val wm = WallpaperManager.getInstance(context)
            val bmp = renderBitmap(quote, theme, city)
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
}
