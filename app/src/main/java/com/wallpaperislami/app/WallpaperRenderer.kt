package com.wallpaperislami.app

import android.app.WallpaperManager
import android.content.ContentValues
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
import android.os.Environment
import android.provider.MediaStore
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

        val next = PrayerTimeHelper.getNextPrayer(city, isEnglish)
        val isLand = width > height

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
            // Atmospheric teal/time-of-day scrim matching Mode Charge
            val scrimAlpha = if (useTimeTint) timePalette.scrimAlpha else 140
            val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    intArrayOf(
                        withAlpha(topC, (scrimAlpha + 26).coerceAtMost(215)),
                        withAlpha(midC, (scrimAlpha - 12).coerceAtLeast(100)),
                        withAlpha(botC, (scrimAlpha + 42).coerceAtMost(225))
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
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

        val transText = if (isEnglish) quote.translationEn else quote.translationId
        val srcText = if (isEnglish) quote.sourceEn else quote.sourceId
        val prayerLabel = if (isEnglish) {
            "NEXT PRAYER: ${next.name.uppercase()}"
        } else {
            "SHOLAT BERIKUTNYA: ${next.name.uppercase()}"
        }
        val prayerRow = PrayerTimeHelper.prayerRowString(city, isEnglish)
        val locationDateLine = "${city.name} • ${next.dateText}"

        if (isLand) {
            drawLandscapeDashboard(
                canvas, width, height, accent, botC, theme.textColor,
                quote.arabic, transText, srcText, prayerLabel, next.time, prayerRow, locationDateLine
            )
        } else {
            drawPortraitDashboard(
                canvas, width, height, accent, botC, theme.textColor,
                quote.arabic, transText, srcText, prayerLabel, next.time, prayerRow, locationDateLine
            )
        }

        return bitmap
    }

    private fun drawLandscapeDashboard(
        canvas: Canvas,
        width: Int,
        height: Int,
        accent: Int,
        botC: Int,
        textColor: Int,
        arabic: String,
        transText: String,
        srcText: String,
        prayerLabel: String,
        nextTime: String,
        prayerRow: String,
        locationDateLine: String
    ) {
        val sx = width / 1920f
        val sy = height / 1080f

        // Left column: subtle Arabic line + location/date (clean space left for tablet's live Lock Screen clock)
        val leftCenterX = width * 0.26f
        val leftTextW = (width * 0.42f).toInt()

        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 238)
            textSize = 46f * sy
            typeface = Typeface.DEFAULT
        }
        val arLayout = buildLayout(arabic, arabicPaint, leftTextW)
        val arY = height * 0.44f - arLayout.height / 2f
        canvas.save()
        canvas.translate(leftCenterX - leftTextW / 2f, arY)
        arLayout.draw(canvas)
        canvas.restore()

        val locPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 225)
            textSize = 27f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText(locationDateLine, leftCenterX, arY + arLayout.height + 54f * sy, locPaint)

        // Subtle divider line on left side
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(accent, 140)
            strokeWidth = 2.5f * sy
        }
        canvas.drawLine(leftCenterX - 90f * sx, arY + arLayout.height + 20f * sy, leftCenterX + 90f * sx, arY + arLayout.height + 20f * sy, divPaint)

        // Right column: exact Mode Charge bordered card + prayer row + quote
        val cardLeft = width * 0.525f
        val cardRight = width * 0.945f
        val rightCenterX = (cardLeft + cardRight) / 2f
        val rightTextW = (cardRight - cardLeft).toInt()

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 245)
            textSize = 25f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val heroTimePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 98f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 232)
            textSize = 21.5f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 228)
            textSize = 24f * sy
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 22f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val trLayout = buildLayout("“$transText”", transPaint, rightTextW - (24 * sx).toInt())
        val cardH = 195f * sy
        val totalRightH = cardH + 40f * sy + 30f * sy + trLayout.height + 36f * sy
        val cardTop = (height - totalRightH) / 2f + 18f * sy
        val cardRect = RectF(cardLeft, cardTop, cardRight, cardTop + cardH)

        // Rounded translucent card with mint border
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(botC, 138)
        }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f * sy
            color = withAlpha(accent, 195)
        }
        val radius = 34f * sy
        canvas.drawRoundRect(cardRect, radius, radius, cardFill)
        canvas.drawRoundRect(cardRect, radius, radius, cardStroke)

        canvas.drawText(prayerLabel, rightCenterX, cardTop + 58f * sy, labelPaint)
        canvas.drawText(nextTime, rightCenterX, cardTop + 154f * sy, heroTimePaint)

        // Prayer schedule row
        val rowY = cardTop + cardH + 42f * sy
        canvas.drawText(prayerRow, rightCenterX, rowY, rowPaint)

        // Quote translation
        val trY = rowY + 26f * sy
        canvas.save()
        canvas.translate(rightCenterX - (rightTextW - (24 * sx).toInt()) / 2f, trY)
        trLayout.draw(canvas)
        canvas.restore()

        // Source reference
        canvas.drawText(srcText, rightCenterX, trY + trLayout.height + 34f * sy, srcPaint)
    }

    private fun drawPortraitDashboard(
        canvas: Canvas,
        width: Int,
        height: Int,
        accent: Int,
        botC: Int,
        textColor: Int,
        arabic: String,
        transText: String,
        srcText: String,
        prayerLabel: String,
        nextTime: String,
        prayerRow: String,
        locationDateLine: String
    ) {
        val sx = width / 1080f
        val sy = height / 1920f
        val centerX = width / 2f

        val cardLeft = 72f * sx
        val cardRight = width - 72f * sx
        val contentW = (cardRight - cardLeft).toInt()

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 245)
            textSize = 30f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val heroTimePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 118f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 232)
            textSize = 26f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 240)
            textSize = 54f * sy
            typeface = Typeface.DEFAULT
        }
        val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 230)
            textSize = 32f * sy
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 28f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val locPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(textColor, 225)
            textSize = 28f * sy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val arLayout = buildLayout(arabic, arabicPaint, contentW)
        val trLayout = buildLayout("“$transText”", transPaint, contentW)

        // Top ~31% left open for phone's native lock-screen clock
        val cardTop = height * 0.36f
        val cardH = 240f * sy
        val cardRect = RectF(cardLeft, cardTop, cardRight, cardTop + cardH)

        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(botC, 142)
        }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.5f * sy
            color = withAlpha(accent, 195)
        }
        val radius = 38f * sy
        canvas.drawRoundRect(cardRect, radius, radius, cardFill)
        canvas.drawRoundRect(cardRect, radius, radius, cardStroke)

        canvas.drawText(prayerLabel, centerX, cardTop + 72f * sy, labelPaint)
        canvas.drawText(nextTime, centerX, cardTop + 188f * sy, heroTimePaint)

        val rowY = cardTop + cardH + 62f * sy
        canvas.drawText(prayerRow, centerX, rowY, rowPaint)

        val arY = rowY + 64f * sy
        canvas.save()
        canvas.translate(centerX - contentW / 2f, arY)
        arLayout.draw(canvas)
        canvas.restore()

        val trY = arY + arLayout.height + 42f * sy
        canvas.save()
        canvas.translate(centerX - contentW / 2f, trY)
        trLayout.draw(canvas)
        canvas.restore()

        canvas.drawText(srcText, centerX, trY + trLayout.height + 46f * sy, srcPaint)
        canvas.drawText(locationDateLine, centerX, height - 115f * sy, locPaint)
    }

    private fun buildLayout(text: CharSequence, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(10f, 1.15f)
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
            val dm = context.resources.displayMetrics
            val isLand = dm.widthPixels > dm.heightPixels
            val w = if (isLand) 1920 else 1080
            val h = if (isLand) 1080 else 1920
            val bmp = renderBitmap(context, quote, theme, city, isEnglish, useTimeTint, width = w, height = h)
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
