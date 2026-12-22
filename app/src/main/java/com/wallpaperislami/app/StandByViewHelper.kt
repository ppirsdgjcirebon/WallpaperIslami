package com.wallpaperislami.app

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.view.Gravity
import android.view.View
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

    fun buildRoot(isLandscape: Boolean, onTapExit: (() -> Unit)? = null): View {
        val city = QuoteData.getActiveCity(context)
        val theme = QuoteData.themes[QuoteData.getThemeIndex(context)]
        val useTint = QuoteData.isTimeTintEnabled(context)
        val palette = QuoteData.getTimePalette(city.tzId)

        val topC = if (useTint) palette.topColor else theme.topColor
        val midC = if (useTint) palette.midColor else theme.midColor
        val botC = if (useTint) palette.bottomColor else theme.bottomColor
        val accent = if (useTint) palette.accentColor else theme.accentColor

        val root = LinearLayout(context).apply {
            orientation = if (isLandscape) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(56, 48, 56, 48)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(topC, midC, botC)
            )
            if (onTapExit != null) {
                setOnClickListener { onTapExit() }
            }
        }

        val leftCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = if (isLandscape) {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            } else {
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            }
        }

        batteryTv = TextView(context).apply {
            textSize = 13f
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        clockTv = TextView(context).apply {
            textSize = if (isLandscape) 68f else 76f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(theme.textColor)
            gravity = Gravity.CENTER
        }
        dateTv = TextView(context).apply {
            textSize = 14f
            setTextColor(theme.textColor)
            alpha = 0.8f
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 28)
        }

        leftCol.addView(batteryTv)
        leftCol.addView(clockTv)
        leftCol.addView(dateTv)

        val rightCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = if (isLandscape) {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = 40
                }
            } else {
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            }
        }

        val cdBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 28, 40, 28)
            background = GradientDrawable().apply {
                cornerRadius = 36f
                setColor(0x33000000)
                setStroke(2, accent)
            }
        }
        nextLabelTv = TextView(context).apply {
            textSize = 13f
            setTextColor(theme.textColor)
            alpha = 0.85f
            gravity = Gravity.CENTER
        }
        countdownTv = TextView(context).apply {
            textSize = 40f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        cdBox.addView(nextLabelTv)
        cdBox.addView(countdownTv)

        prayerRowTv = TextView(context).apply {
            textSize = 12f
            setTextColor(theme.textColor)
            alpha = 0.82f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }

        quoteTv = TextView(context).apply {
            textSize = 13f
            setTextColor(theme.textColor)
            alpha = 0.92f
            gravity = Gravity.CENTER
        }
        sourceTv = TextView(context).apply {
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }

        rightCol.addView(cdBox)
        rightCol.addView(prayerRowTv)
        rightCol.addView(quoteTv)
        rightCol.addView(sourceTv)

        root.addView(leftCol)
        root.addView(rightCol)
        updateTick()
        return root
    }

    fun updateTick() {
        val isEn = QuoteData.isEnglish(context)
        val city = QuoteData.getActiveCity(context)
        val quote = QuoteData.quotes[QuoteData.getQuoteIndex(context)]
        val info = PrayerTimeHelper.getNextPrayer(city, isEn)

        clockTv.text = info.currentClockText
        dateTv.text = "${city.name} • ${info.dateText}"
        nextLabelTv.text = if (isEn) {
            "UNTIL ${info.name.uppercase()} (${info.time})"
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
