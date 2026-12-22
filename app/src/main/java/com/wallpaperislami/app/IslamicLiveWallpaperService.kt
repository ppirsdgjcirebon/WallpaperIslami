package com.wallpaperislami.app

import android.content.Intent
import android.content.IntentFilter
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
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.SurfaceHolder

class IslamicLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = LiveEngine()

    inner class LiveEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var surfW = 0
        private var surfH = 0

        private var bgCache: Bitmap? = null
        private var bgCacheKey = ""

        private val drawTask = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) {
                    val delay = 1000L - (System.currentTimeMillis() % 1000L)
                    handler.postDelayed(this, delay.coerceIn(100L, 1000L))
                }
            }
        }

        private fun withAlpha(color: Int, alpha: Int): Int {
            return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
        }

        private fun getBatteryStatus(): Pair<Boolean, Int> {
            return try {
                val i = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val status = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
                charging to pct
            } catch (_: Exception) {
                false to -1
            }
        }

        private fun getOrBuildBackground(
            w: Int,
            h: Int,
            theme: WallTheme,
            topC: Int,
            midC: Int,
            botC: Int,
            useTimeTint: Boolean,
            scrimAlpha: Int
        ): Bitmap {
            val key = "${w}x${h}_${theme.id}_${topC}_${midC}_${botC}_${useTimeTint}"
            val existing = bgCache
            if (existing != null && !existing.isRecycled && bgCacheKey == key) {
                return existing
            }
            existing?.recycle()
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            if (theme.drawableRes != null) {
                val raw = BitmapFactory.decodeResource(resources, theme.drawableRes)
                if (raw != null) {
                    val srcRatio = raw.width.toFloat() / raw.height.toFloat()
                    val dstRatio = w.toFloat() / h.toFloat()
                    val srcRect = if (srcRatio > dstRatio) {
                        val cropW = (raw.height * dstRatio).toInt()
                        val x = (raw.width - cropW) / 2
                        Rect(x, 0, x + cropW, raw.height)
                    } else {
                        val cropH = (raw.width / dstRatio).toInt()
                        val y = (raw.height - cropH) / 2
                        Rect(0, y, raw.width, y + cropH)
                    }
                    c.drawBitmap(raw, srcRect, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG))
                    raw.recycle()
                }
                val alpha = if (useTimeTint) scrimAlpha else 142
                val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, 0f, h.toFloat(),
                        intArrayOf(
                            withAlpha(topC, (alpha + 24).coerceAtMost(215)),
                            withAlpha(midC, (alpha - 10).coerceAtLeast(100)),
                            withAlpha(botC, (alpha + 44).coerceAtMost(228))
                        ),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), scrimPaint)
            } else {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, w * 0.25f, h.toFloat(),
                        intArrayOf(topC, midC, botC),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)
            }
            bgCache = bmp
            bgCacheKey = key
            return bmp
        }

        private fun buildLayout(text: CharSequence, paint: TextPaint, width: Int): StaticLayout {
            return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(6f, 1.15f)
                .build()
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            if (surfW <= 0 || surfH <= 0) return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas() ?: return
                val ctx = this@IslamicLiveWallpaperService
                val quote = QuoteData.quotes[QuoteData.getQuoteIndex(ctx)]
                val theme = QuoteData.themes[QuoteData.getThemeIndex(ctx)]
                val city = QuoteData.getActiveCity(ctx)
                val isEn = QuoteData.isEnglish(ctx)
                val useTint = QuoteData.isTimeTintEnabled(ctx)
                val showClock = QuoteData.isLiveShowClock(ctx)
                val palette = QuoteData.getTimePalette(city.tzId)

                val accent = if (useTint) palette.accentColor else theme.accentColor
                val topC = if (useTint) palette.topColor else theme.topColor
                val midC = if (useTint) palette.midColor else theme.midColor
                val botC = if (useTint) palette.bottomColor else theme.bottomColor

                val bg = getOrBuildBackground(surfW, surfH, theme, topC, midC, botC, useTint, palette.scrimAlpha)
                canvas.drawBitmap(bg, 0f, 0f, null)

                val next = PrayerTimeHelper.getNextPrayer(city, isEn)
                val (isCharging, pct) = getBatteryStatus()
                val batText = when {
                    pct >= 0 && isCharging -> if (isEn) "⚡ Charging • $pct%" else "⚡ Mengisi Daya • $pct%"
                    pct >= 0 -> "$pct%"
                    else -> if (isCharging) (if (isEn) "⚡ Charging" else "⚡ Mengisi Daya") else ""
                }

                val targetLabel = if (isEn) {
                    "TO ${next.name.uppercase()} (${next.time})"
                } else {
                    "MENUJU ${next.name.uppercase()} (${next.time})"
                }
                val prayerRow = PrayerTimeHelper.prayerRowString(city, isEn)
                val transText = if (isEn) quote.translationEn else quote.translationId
                val srcText = if (isEn) quote.sourceEn else quote.sourceId
                val locationDate = "${city.name} • ${next.dateText}"

                if (surfW > surfH) {
                    if (showClock) {
                        drawLandscapeWithClock(
                            canvas, surfW, surfH, accent, botC,
                            batText, next.currentClockFullText, locationDate,
                            targetLabel, next.countdownText, prayerRow, transText, srcText
                        )
                    } else {
                        drawLandscapeClean(
                            canvas, surfW, surfH, accent, botC,
                            batText, locationDate, targetLabel, next.countdownText,
                            prayerRow, transText, srcText
                        )
                    }
                } else {
                    if (showClock) {
                        drawPortraitWithClock(
                            canvas, surfW, surfH, accent, botC,
                            batText, next.currentClockFullText, locationDate,
                            targetLabel, next.countdownText, prayerRow, transText, srcText
                        )
                    } else {
                        drawPortraitClean(
                            canvas, surfW, surfH, accent, botC,
                            batText, locationDate, targetLabel, next.countdownText,
                            prayerRow, transText, srcText
                        )
                    }
                }
            } catch (_: Exception) {
                // ignore transient surface errors
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Exception) {}
                }
            }
        }

        // UNIVERSAL CLEAN LANDSCAPE (no double clock; leaves top space open for ANY device's Lock Screen clock)
        private fun drawLandscapeClean(
            canvas: Canvas,
            w: Int,
            h: Int,
            accent: Int,
            botC: Int,
            batText: String,
            locationDate: String,
            targetLabel: String,
            countdownText: String,
            prayerRow: String,
            transText: String,
            srcText: String
        ) {
            val sx = w / 1920f
            val sy = h / 1080f
            val cx = w / 2f

            if (batText.isNotEmpty()) {
                val batPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    textSize = 24f * sy
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(batText, 44f * sx, 62f * sy, batPaint)
            }

            // Place sleek mint-bordered countdown card + prayer row + quote in the lower half
            val cardW = w * 0.56f
            val cardLeft = (w - cardW) / 2f
            val cardRight = cardLeft + cardW
            val cardH = 166f * sy
            val cardTop = h * 0.50f
            val cardRect = RectF(cardLeft, cardTop, cardRight, cardTop + cardH)

            val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(botC, 152) }
            val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f * sy
                color = withAlpha(accent, 210)
            }
            val rad = 32f * sy
            canvas.drawRoundRect(cardRect, rad, rad, cardFill)
            canvas.drawRoundRect(cardRect, rad, rad, cardStroke)

            val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 24f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.04f
            }
            val cdPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 80f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.08f
            }
            canvas.drawText(targetLabel, cx, cardTop + 50f * sy, labelPaint)
            canvas.drawText(countdownText, cx, cardTop + 132f * sy, cdPaint)

            val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 238)
                textSize = 24f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val rowY = cardTop + cardH + 46f * sy
            canvas.drawText(prayerRow, cx, rowY, rowPaint)

            val transW = (w * 0.72f).toInt()
            val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 232)
                textSize = 26f * sy
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val trLayout = buildLayout("“$transText”", transPaint, transW)
            val trY = rowY + 26f * sy
            canvas.save()
            canvas.translate(cx - transW / 2f, trY)
            trLayout.draw(canvas)
            canvas.restore()

            val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 23f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val srcY = trY + trLayout.height + 34f * sy
            canvas.drawText(srcText, cx, srcY, srcPaint)

            val locPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 210)
                textSize = 22f * sy
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(locationDate, cx, (h - 52f * sy).coerceAtLeast(srcY + 34f * sy), locPaint)
        }

        // UNIVERSAL CLEAN PORTRAIT (no double clock; leaves top 38% open for ANY phone's Lock Screen clock)
        private fun drawPortraitClean(
            canvas: Canvas,
            w: Int,
            h: Int,
            accent: Int,
            botC: Int,
            batText: String,
            locationDate: String,
            targetLabel: String,
            countdownText: String,
            prayerRow: String,
            transText: String,
            srcText: String
        ) {
            val sx = w / 1080f
            val sy = h / 1920f
            val cx = w / 2f

            if (batText.isNotEmpty()) {
                val batPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    textSize = 28f * sy
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(batText, 48f * sx, 92f * sy, batPaint)
            }

            val cardLeft = 68f * sx
            val cardRight = w - 68f * sx
            val contentW = (cardRight - cardLeft).toInt()
            val cardTop = h * 0.40f
            val cardH = 230f * sy
            val cardRect = RectF(cardLeft, cardTop, cardRight, cardTop + cardH)

            val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(botC, 152) }
            val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.5f * sy
                color = withAlpha(accent, 210)
            }
            val rad = 36f * sy
            canvas.drawRoundRect(cardRect, rad, rad, cardFill)
            canvas.drawRoundRect(cardRect, rad, rad, cardStroke)

            val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 30f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cdPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 104f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.08f
            }
            canvas.drawText(targetLabel, cx, cardTop + 70f * sy, labelPaint)
            canvas.drawText(countdownText, cx, cardTop + 178f * sy, cdPaint)

            val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 238)
                textSize = 26f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val rowY = cardTop + cardH + 68f * sy
            canvas.drawText(prayerRow, cx, rowY, rowPaint)

            val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 232)
                textSize = 33f * sy
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val trLayout = buildLayout("“$transText”", transPaint, contentW)
            val trY = rowY + 56f * sy
            canvas.save()
            canvas.translate(cx - contentW / 2f, trY)
            trLayout.draw(canvas)
            canvas.restore()

            val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 29f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(srcText, cx, trY + trLayout.height + 50f * sy, srcPaint)

            val locPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 215)
                textSize = 27f * sy
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(locationDate, cx, h - 135f * sy, locPaint)
        }

        // OPTIONAL FULL CLOCK LANDSCAPE (exact match to Mode Charge screenshot)
        private fun drawLandscapeWithClock(
            canvas: Canvas,
            w: Int,
            h: Int,
            accent: Int,
            botC: Int,
            batText: String,
            clockText: String,
            locationDate: String,
            targetLabel: String,
            countdownText: String,
            prayerRow: String,
            transText: String,
            srcText: String
        ) {
            val sx = w / 1920f
            val sy = h / 1080f

            if (batText.isNotEmpty()) {
                val batPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    textSize = 26f * sy
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(batText, 44f * sx, 68f * sy, batPaint)
            }

            val leftCenterX = w * 0.275f
            val clockPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 112f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.08f
            }
            val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 232)
                textSize = 26f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val clockY = h * 0.54f
            canvas.drawText(clockText, leftCenterX, clockY, clockPaint)
            canvas.drawText(locationDate, leftCenterX, clockY + 56f * sy, datePaint)

            val cardLeft = w * 0.525f
            val cardRight = w * 0.955f
            val rightCenterX = (cardLeft + cardRight) / 2f
            val rightW = (cardRight - cardLeft).toInt()

            val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 25f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.04f
            }
            val cdPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 86f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.08f
            }
            val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 238)
                textSize = 21.5f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 230)
                textSize = 23.5f * sy
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 22f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val trLayout = buildLayout("“$transText”", transPaint, (rightW - 24 * sx).toInt())
            val cardH = 186f * sy
            val totalRightH = cardH + 38f * sy + 28f * sy + trLayout.height + 34f * sy
            val cardTop = (h - totalRightH) / 2f + 34f * sy
            val cardRect = RectF(cardLeft, cardTop, cardRight, cardTop + cardH)

            val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(botC, 145) }
            val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f * sy
                color = withAlpha(accent, 210)
            }
            val rad = 32f * sy
            canvas.drawRoundRect(cardRect, rad, rad, cardFill)
            canvas.drawRoundRect(cardRect, rad, rad, cardStroke)

            canvas.drawText(targetLabel, rightCenterX, cardTop + 56f * sy, labelPaint)
            canvas.drawText(countdownText, rightCenterX, cardTop + 148f * sy, cdPaint)

            val rowY = cardTop + cardH + 40f * sy
            canvas.drawText(prayerRow, rightCenterX, rowY, rowPaint)

            val trY = rowY + 26f * sy
            canvas.save()
            canvas.translate(rightCenterX - ((rightW - 24 * sx) / 2f), trY)
            trLayout.draw(canvas)
            canvas.restore()

            canvas.drawText(srcText, rightCenterX, trY + trLayout.height + 32f * sy, srcPaint)
        }

        // OPTIONAL FULL CLOCK PORTRAIT
        private fun drawPortraitWithClock(
            canvas: Canvas,
            w: Int,
            h: Int,
            accent: Int,
            botC: Int,
            batText: String,
            clockText: String,
            locationDate: String,
            targetLabel: String,
            countdownText: String,
            prayerRow: String,
            transText: String,
            srcText: String
        ) {
            val sx = w / 1080f
            val sy = h / 1920f
            val cx = w / 2f

            if (batText.isNotEmpty()) {
                val batPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    textSize = 30f * sy
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(batText, 48f * sx, 92f * sy, batPaint)
            }

            val clockPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 132f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.08f
            }
            val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 232)
                textSize = 30f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val clockY = h * 0.34f
            canvas.drawText(clockText, cx, clockY, clockPaint)
            canvas.drawText(locationDate, cx, clockY + 62f * sy, datePaint)

            val cardLeft = 68f * sx
            val cardRight = w - 68f * sx
            val contentW = (cardRight - cardLeft).toInt()
            val cardTop = clockY + 135f * sy
            val cardH = 225f * sy
            val cardRect = RectF(cardLeft, cardTop, cardRight, cardTop + cardH)

            val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(botC, 145) }
            val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.5f * sy
                color = withAlpha(accent, 210)
            }
            val rad = 36f * sy
            canvas.drawRoundRect(cardRect, rad, rad, cardFill)
            canvas.drawRoundRect(cardRect, rad, rad, cardStroke)

            val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 30f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cdPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 104f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.08f
            }
            canvas.drawText(targetLabel, cx, cardTop + 68f * sy, labelPaint)
            canvas.drawText(countdownText, cx, cardTop + 176f * sy, cdPaint)

            val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 238)
                textSize = 25f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val rowY = cardTop + cardH + 62f * sy
            canvas.drawText(prayerRow, cx, rowY, rowPaint)

            val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(Color.WHITE, 230)
                textSize = 31f * sy
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val trLayout = buildLayout("“$transText”", transPaint, contentW)
            val trY = rowY + 46f * sy
            canvas.save()
            canvas.translate(cx - contentW / 2f, trY)
            trLayout.draw(canvas)
            canvas.restore()

            val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 28f * sy
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(srcText, cx, trY + trLayout.height + 44f * sy, srcPaint)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfW = width
            surfH = height
            bgCacheKey = ""
            drawFrame()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(drawTask)
            if (visible) {
                drawFrame()
                handler.post(drawTask)
            }
        }

        override fun onDestroy() {
            handler.removeCallbacks(drawTask)
            bgCache?.recycle()
            bgCache = null
            super.onDestroy()
        }
    }
}
