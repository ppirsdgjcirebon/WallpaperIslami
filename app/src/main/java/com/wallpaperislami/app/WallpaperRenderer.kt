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

        // Subtle outer frame border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = theme.accentColor
            alpha = 46
        }
        canvas.drawRect(56f, 56f, width - 56f, height - 56f, borderPaint)

        // Reserved upper zone (~30%) for Android system Lock Screen Clock,
        // separated by a delicate horizontal accent line.
        val clockZoneBottom = height * 0.31f
        val sepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 65
            strokeWidth = 2f
        }
        canvas.drawLine(width * 0.22f, clockZoneBottom, width * 0.78f, clockZoneBottom, sepPaint)

        // Footer zone reserved for prayer times
        val footerTop = height - 185f
        val availableHeight = footerTop - (clockZoneBottom + 48f)

        val textWidth = width - 190

        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val pillW = badgePaint.measureText(quote.label) + 72f
        val pillH = 56f

        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = 64f
            typeface = Typeface.DEFAULT
        }
        val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val arLayout = buildLayout(quote.arabic, arabicPaint, textWidth)
        val trLayout = buildLayout("“${quote.translation}”", transPaint, textWidth)

        val totalH = pillH + 46f + arLayout.height + 48f + trLayout.height + 64f
        var y = clockZoneBottom + 48f + ((availableHeight - totalH) / 2f).coerceAtLeast(16f)

        // Draw category pill badge
        val pillRect = RectF((width - pillW) / 2f, y, (width + pillW) / 2f, y + pillH)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 36
        }
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = theme.accentColor
            alpha = 110
        }
        canvas.drawRoundRect(pillRect, 28f, 28f, pillBg)
        canvas.drawRoundRect(pillRect, 28f, 28f, pillStroke)
        canvas.drawText(quote.label, width / 2f, y + 38f, badgePaint)
        y += pillH + 46f

        // Draw Arabic text
        canvas.save()
        canvas.translate((width - textWidth) / 2f, y)
        arLayout.draw(canvas)
        canvas.restore()
        y += arLayout.height + 24f

        // Accent divider between Arabic and Translation
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 175
            strokeWidth = 3f
        }
        canvas.drawLine(width / 2f - 105f, y, width / 2f - 18f, y, divPaint)
        canvas.drawLine(width / 2f + 18f, y, width / 2f + 105f, y, divPaint)
        canvas.drawCircle(width / 2f, y, 5.5f, divPaint)
        y += 30f

        // Draw Translation
        canvas.save()
        canvas.translate((width - textWidth) / 2f, y)
        trLayout.draw(canvas)
        canvas.restore()
        y += trLayout.height + 42f

        // Draw Source
        canvas.drawText(quote.source, width / 2f, y, srcPaint)

        // Footer Prayer Times (cleanly separated at bottom)
        val footerCityPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 220
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            alpha = 205
            textSize = 25f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("${city.name} (${city.tzLabel})", width / 2f, height - 138f, footerCityPaint)
        val prayerLine = "Subuh ${city.subuh}  •  Dzuhur ${city.dzuhur}  •  Ashar ${city.ashar}  •  Maghrib ${city.maghrib}  •  Isya ${city.isya}"
        canvas.drawText(prayerLine, width / 2f, height - 98f, footerPaint)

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
