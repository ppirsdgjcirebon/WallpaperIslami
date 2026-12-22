package com.wallpaperislami.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var previewCard: LinearLayout
    private lateinit var badgeTv: TextView
    private lateinit var arabicTv: TextView
    private lateinit var transTv: TextView
    private lateinit var sourceTv: TextView
    private lateinit var prayerSummaryTv: TextView
    private lateinit var prayerDetailTv: TextView
    private lateinit var themeBtn: Button
    private lateinit var gpsBtn: Button
    private lateinit var cityBtn: Button
    private lateinit var autoBtn: Button

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchDeviceLocation()
        } else {
            Toast.makeText(this, "Izin lokasi ditolak. Kamu tetap bisa pilih kota manual.", Toast.LENGTH_SHORT).show()
        }
    }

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
            text = "Wallpaper Islami v1.1"
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
        }
        val subtitle = TextView(this).apply {
            text = "Lock Screen Ayat/Hadits • GPS Otomatis • Mode Charge"
            textSize = 13f
            setTextColor(0xFF94A3B8.toInt())
            setPadding(0, 4, 0, 28)
        }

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
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(0xFF6EE7B7.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 4)
        }
        prayerDetailTv = TextView(this).apply {
            textSize = 11.5f
            setTextColor(0xFFCBD5E1.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 20)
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
                val c = QuoteData.getActiveCity(this@MainActivity)
                val ok = WallpaperRenderer.applyLockScreenWallpaper(this@MainActivity, q, t, c)
                Toast.makeText(
                    this@MainActivity,
                    if (ok) "Wallpaper lock screen berhasil dipasang!" else "Gagal memasang wallpaper.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        gpsBtn = Button(this).apply {
            text = "Deteksi Lokasi Otomatis (GPS)"
            setOnClickListener {
                requestAndFetchLocation()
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
        root.addView(prayerDetailTv)
        root.addView(navRow)
        root.addView(applyBtn)
        root.addView(gpsBtn)
        root.addView(themeBtn)
        root.addView(cityBtn)
        root.addView(autoBtn)
        root.addView(standByPreviewBtn)
        root.addView(openDreamBtn)

        scroll.addView(root)
        setContentView(scroll)
        render()

        // Automatically try to detect location on launch if permission is already granted
        if (hasLocationPermission() && QuoteData.isAutoLocationEnabled(this)) {
            fetchDeviceLocation(silent = true)
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private fun requestAndFetchLocation() {
        if (hasLocationPermission()) {
            fetchDeviceLocation(silent = false)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchDeviceLocation(silent: Boolean = false) {
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        var best: Location? = null
        for (p in providers) {
            try {
                if (lm.isProviderEnabled(p)) {
                    val loc = lm.getLastKnownLocation(p)
                    if (loc != null && (best == null || loc.time > best.time)) {
                        best = loc
                    }
                }
            } catch (_: Exception) {
            }
        }

        if (best != null) {
            resolveCityAndSave(best, silent)
            return
        }

        // Request a single fresh location update if no cached location exists
        var handled = false
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (handled) return
                handled = true
                try {
                    lm.removeUpdates(this)
                } catch (_: Exception) {
                }
                resolveCityAndSave(location, silent)
            }
        }

        var requested = false
        for (p in providers) {
            try {
                if (lm.isProviderEnabled(p)) {
                    lm.requestLocationUpdates(p, 0L, 0f, listener, Looper.getMainLooper())
                    requested = true
                }
            } catch (_: Exception) {
            }
        }

        if (!requested && !silent) {
            Toast.makeText(this, "Aktifkan GPS/Lokasi di pengaturan HP dulu.", Toast.LENGTH_SHORT).show()
        } else if (requested && !silent) {
            Toast.makeText(this, "Mencari lokasi saat ini...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resolveCityAndSave(location: Location, silent: Boolean) {
        val lat = location.latitude
        val lng = location.longitude
        Thread {
            var cityName = String.format(Locale.US, "%.2f, %.2f", lat, lng)
            try {
                val geocoder = Geocoder(this, Locale("id", "ID"))
                @Suppress("DEPRECATION")
                val list = geocoder.getFromLocation(lat, lng, 1)
                val addr = list?.firstOrNull()
                if (addr != null) {
                    cityName = addr.subAdminArea ?: addr.locality ?: addr.adminArea ?: cityName
                }
            } catch (_: Exception) {
                // Keep coordinate fallback when offline without geocoder cache
            }

            QuoteData.saveAutoLocation(this, lat, lng, cityName)
            runOnUiThread {
                render()
                if (!silent) {
                    Toast.makeText(this, "Lokasi otomatis: $cityName", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun updatePrayerSummary() {
        val city = QuoteData.getActiveCity(this)
        val info = PrayerTimeHelper.getNextPrayer(city)
        val modeTag = if (city.key == "auto") "GPS" else "Manual"
        prayerSummaryTv.text = "${city.name} ($modeTag • ${city.tzLabel}) • Menuju ${info.name} ${info.time} (-${info.countdownText})"
        prayerDetailTv.text = "Subuh ${city.subuh}  |  Dzuhur ${city.dzuhur}  |  Ashar ${city.ashar}  |  Maghrib ${city.maghrib}  |  Isya ${city.isya}"
    }

    private fun render() {
        val q = QuoteData.quotes[QuoteData.getQuoteIndex(this)]
        val t = QuoteData.themes[QuoteData.getThemeIndex(this)]
        val c = QuoteData.getActiveCity(this)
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
        gpsBtn.text = if (c.key == "auto") "Perbarui Lokasi GPS (${c.name})" else "Deteksi Lokasi Otomatis (GPS)"
        cityBtn.text = if (c.key == "auto") "Atau Pilih Kota Manual" else "Ganti Kota Manual: ${c.name}"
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
