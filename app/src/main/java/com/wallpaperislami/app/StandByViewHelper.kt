package com.wallpaperislami.app

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class StandByViewHelper(private val context: Context) {
    private lateinit var clockTv: TextView
    private lateinit var dateTv: TextView
    private lateinit var batteryTv: TextView
    private lateinit var nextLabelTv: TextView
    private lateinit var countdownTv: TextView
    private lateinit var prayerRowTv: TextView
    private lateinit var quoteTv: TextView
    private lateinit var sourceTv: TextView

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }

    fun buildRoot(
        isLandscape: Boolean,
        onTapRotate: (() -> Unit)? = null,
        onTapExit: (() -> Unit)? = null
    ): View {
        val city = QuoteData.getActiveCity(context)
        val theme = QuoteData.themes[QuoteData.getThemeIndex(context)]
        val useTint = QuoteData.isTimeTintEnabled(context)
        val palette = QuoteData.getTimePalette(city.tzId)
        val isEn = QuoteData.isEnglish(context)

        val topC = if (useTint) palette.topColor else theme.topColor
        val midC = if (useTint) palette.midColor else theme.midColor
        val botC = if (useTint) palette.bottomColor else theme.bottomColor
        val accent = if (useTint) palette.accentColor else theme.accentColor

        val frame = FrameLayout(context)

        // 1. Background image matching user's chosen wallpaper (Mekkah, Nabawi, Al-Aqsa, Istiqlal)
        if (theme.drawableRes != null) {
            val bgIv = ImageView(context).apply {
                setImageResource(theme.drawableRes)
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            frame.addView(bgIv)

            val scrim = View(context).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(
                        withAlpha(topC, 175),
                        withAlpha(midC, 145),
                        withAlpha(botC, 215)
                    )
                )
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            frame.addView(scrim)
        } else {
            val grad = View(context).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(topC, midC, botC)
                )
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            frame.addView(grad)
        }

        // 2. Main Foreground Content
        val outer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(44, 36, 44, 36)
        }

        // Top bar: Battery status + optional Rotate button
        val topBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        batteryTv = TextView(context).apply {
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(accent)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        topBar.addView(batteryTv)

        if (onTapRotate != null) {
            val rotBtn = TextView(context).apply {
                text = if (isLandscape) (if (isEn) "↻ Portrait" else "↻ Tegak") else (if (isEn) "↻ Landscape" else "↻ Lanskap")
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(24, 12, 24, 12)
                background = GradientDrawable().apply {
                    cornerRadius = 28f
                    setColor(0x55000000)
                    setStroke(2, withAlpha(accent, 170))
                }
                setOnClickListener { onTapRotate() }
            }
            topBar.addView(rotBtn)
        }

        if (onTapExit != null) {
            val closeBtn = TextView(context).apply {
                text = if (isEn) "✕ Close" else "✕ Tutup"
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(24, 12, 24, 12)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginStart = 12 }
                background = GradientDrawable().apply {
                    cornerRadius = 28f
                    setColor(0x55000000)
                    setStroke(2, 0x66FFFFFF)
                }
                setOnClickListener { onTapExit() }
            }
            topBar.addView(closeBtn)
        }
        outer.addView(topBar)

        // Center Adaptive Layout (Portrait = Vertical Stack, Landscape = 2 Columns)
        val content = LinearLayout(context).apply {
            orientation = if (isLandscape) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val leftCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = if (isLandscape) {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.08f)
            } else {
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            }
        }

        // HUGE Live Clock with seconds (HH:mm:ss)
        clockTv = TextView(context).apply {
            textSize = if (isLandscape) 58f else 56f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setShadowLayer(12f, 0f, 3f, 0xAA000000.toInt())
        }
        dateTv = TextView(context).apply {
            textSize = if (isLandscape) 13.5f else 14f
            setTextColor(Color.WHITE)
            alpha = 0.9f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, if (isLandscape) 0 else 28)
        }
        leftCol.addView(clockTv)
        leftCol.addView(dateTv)

        val rightCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = if (isLandscape) {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = 32
                }
            } else {
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            }
        }

        val cdBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 26, 36, 26)
            background = GradientDrawable().apply {
                cornerRadius = 36f
                setColor(withAlpha(botC, 170))
                setStroke(3, accent)
            }
        }
        nextLabelTv = TextView(context).apply {
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        countdownTv = TextView(context).apply {
            textSize = if (isLandscape) 36f else 40f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        cdBox.addView(nextLabelTv)
        cdBox.addView(countdownTv)

        prayerRowTv = TextView(context).apply {
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(Color.WHITE)
            alpha = 0.9f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 18)
        }

        quoteTv = TextView(context).apply {
            textSize = 12.5f
            setTextColor(Color.WHITE)
            alpha = 0.92f
            gravity = Gravity.CENTER
        }
        sourceTv = TextView(context).apply {
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 0)
        }

        rightCol.addView(cdBox)
        rightCol.addView(prayerRowTv)
        rightCol.addView(quoteTv)
        rightCol.addView(sourceTv)

        content.addView(leftCol)
        content.addView(rightCol)
        outer.addView(content)
        frame.addView(outer)

        updateTick()
        return frame
    }

    fun updateTick() {
        val isEn = QuoteData.isEnglish(context)
        val city = QuoteData.getActiveCity(context)
        val quote = QuoteData.quotes[QuoteData.getQuoteIndex(context)]
        val info = PrayerTimeHelper.getNextPrayer(city, isEn)

        clockTv.text = info.currentClockFullText
        dateTv.text = "${city.name} • ${info.dateText}"
        nextLabelTv.text = if (isEn) {
            "COUNTDOWN TO ${info.name.uppercase()} (${info.time})"
        } else {
            "MENUJU ${info.name.uppercase()} (${info.time})"
        }
        countdownTv.text = info.countdownText
        prayerRowTv.text = PrayerTimeHelper.prayerRowString(city, isEn)
        quoteTv.text = "“${if (isEn) quote.translationEn else quote.translationId}”"
        sourceTv.text = if (isEn) quote.sourceEn else quote.sourceId

        val bm = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = bm?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = bm?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = bm?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        batteryTv.text = if (isCharging) {
            if (isEn) "⚡ Charging • $pct%" else "⚡ Mengisi Daya • $pct%"
        } else {
            if (isEn) "Battery • $pct%" else "Baterai • $pct%"
        }
    }

    fun isLandscape(): Boolean {
        return context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }
}
