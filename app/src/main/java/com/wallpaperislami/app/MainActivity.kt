package com.wallpaperislami.app

import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var previewCard: LinearLayout
    private lateinit var badgeTv: TextView
    private lateinit var arabicTv: TextView
    private lateinit var transTv: TextView
    private lateinit var sourceTv: TextView
    private lateinit var prayerSummaryTv: TextView
    private lateinit var themeBtn: Button
    private lateinit var cityBtn: Button
    private lateinit var autoBtn: Button

    private val ticker = object : Runnable {
        override fun run() {
            updatePrayerSummary()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(44, 52, 44, 60)
        }

        val title = TextView(this).apply {
            text = "Wallpaper Islami"
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
        }
        val subtitle = TextView(this).apply {
            text = "Lock Screen Ayat/Hadits • Jadwal Sholat • Mode Charge"
            textSize = 13f
            setTextColor(0xFF94A3B8.toInt())
            setPadding(0, 4, 0, 28)
        }

        // Preview Card
        previewCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(44, 52, 44, 52)
        }
        badgeTv = TextView(this).apply {
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        arabicTv = TextView(this).apply {
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 20)
        }
        transTv = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        sourceTv = TextView(this).apply {
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        previewCard.addView(badgeTv)
        previewCard.addView(arabicTv)
        previewCard.addView(transTv)
        previewCard.addView(sourceTv)

        prayerSummaryTv = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFF6EE7B7.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }

        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val prevBtn = Button(this).apply {
            text = "← Sebelumnya"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                QuoteData.setQuoteIndex(this@MainActivity, QuoteData.getQuoteIndex(this@MainActivity) - 1)
                render()
            }
        }
        val nextBtn = Button(this).apply {
            text = "Berikutnya →"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                QuoteData.setQuoteIndex(this@MainActivity, QuoteData.getQuoteIndex(this@MainActivity) + 1)
                render()
            }
        }
        navRow.addView(prevBtn)
        navRow.addView(nextBtn)

        val applyBtn = Button(this).apply {
            text = "Pasang Jadi Wallpaper Lock Screen"
            setOnClickListener {
                val q = QuoteData.quotes[QuoteData.getQuoteIndex(this@MainActivity)]
                val t = QuoteData.themes[QuoteData.getThemeIndex(this@MainActivity)]
                val c = QuoteData.cities[QuoteData.getCityIndex(this@MainActivity)]
                val ok = WallpaperRenderer.applyLockScreenWallpaper(this@MainActivity, q, t, c)
                Toast.makeText(
                    this@MainActivity,
                    if (ok) "Wallpaper lock screen berhasil dipasang!" else "Gagal memasang wallpaper.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        themeBtn = Button(this).apply {
            setOnClickListener {
                QuoteData.setThemeIndex(this@MainActivity, QuoteData.getThemeIndex(this@MainActivity) + 1)
                render()
            }
        }

        cityBtn = Button(this).apply {
            setOnClickListener {
                QuoteData.setCityIndex(this@MainActivity, QuoteData.getCityIndex(this@MainActivity) + 1)
                render()
            }
        }

        autoBtn = Button(this).apply {
            setOnClickListener {
                val currentlyOn = QuoteData.isAutoEnabled(this@MainActivity)
                if (currentlyOn) {
                    WallpaperWorker.cancel(this@MainActivity)
                    Toast.makeText(this@MainActivity, "Ganti otomatis dimatikan.", Toast.LENGTH_SHORT).show()
                } else {
                    WallpaperWorker.schedule(this@MainActivity, 6)
                    Toast.makeText(this@MainActivity, "Aktif! Wallpaper ganti otomatis tiap 6 jam.", Toast.LENGTH_SHORT).show()
                }
                render()
            }
        }

        val standByPreviewBtn = Button(this).apply {
            text = "Buka Pratinjau Mode Charge (Portrait/Lanskap)"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, StandByActivity::class.java))
            }
        }

        val openDreamBtn = Button(this).apply {
            text = "Atur Screen Saver Saat Di-Charge"
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_DREAM_SETTINGS))
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Buka Pengaturan → Tampilan → Screen saver.", Toast.LENGTH_LONG).show()
                }
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(previewCard)
        root.addView(prayerSummaryTv)
        root.addView(navRow)
        root.addView(applyBtn)
        root.addView(themeBtn)
        root.addView(cityBtn)
        root.addView(autoBtn)
        root.addView(standByPreviewBtn)
        root.addView(openDreamBtn)

        scroll.addView(root)
        setContentView(scroll)
        render()
    }

    private fun updatePrayerSummary() {
        val city = QuoteData.cities[QuoteData.getCityIndex(this)]
        val info = PrayerTimeHelper.getNextPrayer(city)
        prayerSummaryTv.text = "${city.name} (${city.tzLabel}) • Menuju ${info.name} ${info.time} (-${info.countdownText})"
    }

    private fun render() {
        val q = QuoteData.quotes[QuoteData.getQuoteIndex(this)]
        val t = QuoteData.themes[QuoteData.getThemeIndex(this)]
        val c = QuoteData.cities[QuoteData.getCityIndex(this)]
        val autoOn = QuoteData.isAutoEnabled(this)

        previewCard.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(t.topColor, t.midColor, t.bottomColor)
        ).apply {
            cornerRadius = 40f
            setStroke(2, t.accentColor)
        }

        badgeTv.text = q.label
        badgeTv.setTextColor(t.accentColor)
        arabicTv.text = q.arabic
        arabicTv.setTextColor(t.textColor)
        transTv.text = "“${q.translation}”"
        transTv.setTextColor(t.textColor)
        sourceTv.text = q.source
        sourceTv.setTextColor(t.accentColor)

        themeBtn.text = "Ganti Tema: ${t.name}"
        cityBtn.text = "Ganti Kota: ${c.name} (${c.tzLabel})"
        autoBtn.text = if (autoOn) "Ganti Otomatis (6 Jam): AKTIF" else "Aktifkan Ganti Otomatis (6 Jam)"
        updatePrayerSummary()
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        super.onPause()
    }
}
