package com.wallpaperislami.app

import android.Manifest
import android.app.WallpaperManager
import android.content.ComponentName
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
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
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
    private lateinit var titleTv: TextView
    private lateinit var subtitleTv: TextView
    private lateinit var previewIv: ImageView
    private lateinit var prayerSummaryTv: TextView
    private lateinit var prayerDetailTv: TextView
    private lateinit var prevBtn: Button
    private lateinit var nextBtn: Button
    private lateinit var liveWpBtn: Button
    private lateinit var liveClockToggleBtn: Button
    private lateinit var applyBtn: Button
    private lateinit var saveBtn: Button
    private lateinit var saveSettingsBtn: Button
    private lateinit var permHeaderTv: TextView
    private lateinit var notifSettingBtn: Button
    private lateinit var popupPermBtn: Button
    private lateinit var overlayPermBtn: Button
    private lateinit var batterySettingBtn: Button
    private lateinit var themeBtn: Button
    private lateinit var timeTintBtn: Button
    private lateinit var langBtn: Button
    private lateinit var gpsBtn: Button
    private lateinit var cityBtn: Button
    private lateinit var autoBtn: Button
    private lateinit var autoChargeBtn: Button
    private lateinit var standByPreviewBtn: Button
    private lateinit var standByLandBtn: Button
    private lateinit var openDreamBtn: Button

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchDeviceLocation()
        } else {
            val isEn = QuoteData.isEnglish(this)
            Toast.makeText(
                this,
                if (isEn) "Location denied. You can still select a city manually." else "Izin lokasi ditolak. Kamu tetap bisa pilih kota manual.",
                Toast.LENGTH_SHORT
            ).show()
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
            setPadding(40, 44, 40, 56)
        }

        titleTv = TextView(this).apply {
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
        }
        subtitleTv = TextView(this).apply {
            textSize = 12.5f
            setTextColor(0xFF94A3B8.toInt())
            setPadding(0, 4, 0, 22)
        }

        // Exact rendered preview of the Full HD Lock Screen wallpaper!
        previewIv = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                920
            ).apply {
                bottomMargin = 16
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        prayerSummaryTv = TextView(this).apply {
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(0xFF6EE7B7.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 4)
        }
        prayerDetailTv = TextView(this).apply {
            textSize = 11f
            setTextColor(0xFFCBD5E1.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 18)
        }

        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        prevBtn = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                QuoteData.setQuoteIndex(this@MainActivity, QuoteData.getQuoteIndex(this@MainActivity) - 1)
                render()
            }
        }
        nextBtn = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                QuoteData.setQuoteIndex(this@MainActivity, QuoteData.getQuoteIndex(this@MainActivity) + 1)
                render()
            }
        }
        navRow.addView(prevBtn)
        navRow.addView(nextBtn)

        liveWpBtn = Button(this).apply {
            setOnClickListener {
                val isEn = QuoteData.isEnglish(this@MainActivity)
                try {
                    val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                        putExtra(
                            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                            ComponentName(this@MainActivity, IslamicLiveWallpaperService::class.java)
                        )
                    }
                    startActivity(intent)
                } catch (_: Exception) {
                    try {
                        startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
                    } catch (_: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            if (isEn) "Device does not support Live Wallpaper picker." else "Perangkat tidak mendukung pemilih Live Wallpaper.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        liveClockToggleBtn = Button(this).apply {
            setOnClickListener {
                val cur = QuoteData.isLiveShowClock(this@MainActivity)
                QuoteData.setLiveShowClock(this@MainActivity, !cur)
                render()
            }
        }

        applyBtn = Button(this).apply {
            setOnClickListener {
                val q = QuoteData.quotes[QuoteData.getQuoteIndex(this@MainActivity)]
                val t = QuoteData.themes[QuoteData.getThemeIndex(this@MainActivity)]
                val c = QuoteData.getActiveCity(this@MainActivity)
                val isEn = QuoteData.isEnglish(this@MainActivity)
                val useTint = QuoteData.isTimeTintEnabled(this@MainActivity)
                val ok = WallpaperRenderer.applyLockScreenWallpaper(this@MainActivity, q, t, c, isEn, useTint)
                Toast.makeText(
                    this@MainActivity,
                    if (ok) {
                        if (isEn) "Full HD lock screen wallpaper applied!" else "Wallpaper Full HD lock screen berhasil dipasang!"
                    } else {
                        if (isEn) "Failed to apply wallpaper." else "Gagal memasang wallpaper."
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        saveBtn = Button(this).apply {
            setOnClickListener {
                val q = QuoteData.quotes[QuoteData.getQuoteIndex(this@MainActivity)]
                val t = QuoteData.themes[QuoteData.getThemeIndex(this@MainActivity)]
                val c = QuoteData.getActiveCity(this@MainActivity)
                val isEn = QuoteData.isEnglish(this@MainActivity)
                val useTint = QuoteData.isTimeTintEnabled(this@MainActivity)
                val dm = resources.displayMetrics
                val isLand = dm.widthPixels > dm.heightPixels
                val ok = WallpaperRenderer.saveToGallery(this@MainActivity, q, t, c, isEn, useTint, landscape = isLand)
                Toast.makeText(
                    this@MainActivity,
                    if (ok) {
                        if (isEn) "Saved to Gallery (Pictures/WallpaperIslami)!" else "Berhasil disimpan ke Galeri (Pictures/WallpaperIslami)!"
                    } else {
                        if (isEn) "Failed to save image." else "Gagal menyimpan gambar."
                    },
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        saveSettingsBtn = Button(this).apply {
            setOnClickListener {
                val isEn = QuoteData.isEnglish(this@MainActivity)
                QuoteData.getPrefs(this@MainActivity).edit().commit()
                Toast.makeText(
                    this@MainActivity,
                    if (isEn) "All settings saved!" else "Semua pengaturan berhasil disimpan!",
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

        timeTintBtn = Button(this).apply {
            setOnClickListener {
                val cur = QuoteData.isTimeTintEnabled(this@MainActivity)
                QuoteData.setTimeTintEnabled(this@MainActivity, !cur)
                render()
            }
        }

        langBtn = Button(this).apply {
            setOnClickListener {
                QuoteData.toggleLanguage(this@MainActivity)
                render()
            }
        }

        gpsBtn = Button(this).apply {
            setOnClickListener { requestAndFetchLocation() }
        }

        cityBtn = Button(this).apply {
            setOnClickListener {
                QuoteData.setCityIndex(this@MainActivity, QuoteData.getCityIndex(this@MainActivity) + 1)
                render()
            }
        }

        autoBtn = Button(this).apply {
            setOnClickListener {
                val isEn = QuoteData.isEnglish(this@MainActivity)
                val currentlyOn = QuoteData.isAutoEnabled(this@MainActivity)
                if (currentlyOn) {
                    WallpaperWorker.cancel(this@MainActivity)
                    Toast.makeText(this@MainActivity, if (isEn) "Auto-change turned off." else "Ganti otomatis dimatikan.", Toast.LENGTH_SHORT).show()
                } else {
                    WallpaperWorker.schedule(this@MainActivity, 6)
                    Toast.makeText(this@MainActivity, if (isEn) "Auto-change enabled (every 6h)." else "Aktif! Wallpaper ganti otomatis tiap 6 jam.", Toast.LENGTH_SHORT).show()
                }
                render()
            }
        }

        autoChargeBtn = Button(this).apply {
            setOnClickListener {
                val isEn = QuoteData.isEnglish(this@MainActivity)
                val cur = QuoteData.isAutoChargeEnabled(this@MainActivity)
                QuoteData.setAutoChargeEnabled(this@MainActivity, !cur)
                if (!cur) ChargingMonitorService.start(this@MainActivity) else ChargingMonitorService.stop(this@MainActivity)
                Toast.makeText(
                    this@MainActivity,
                    if (!cur) {
                        if (isEn) "Auto charging alert enabled!" else "Notifikasi otomatis Mode Charge aktif!"
                    } else {
                        if (isEn) "Auto charging alert turned off." else "Notifikasi otomatis Mode Charge dimatikan."
                    },
                    Toast.LENGTH_SHORT
                ).show()
                render()
            }
        }

        standByPreviewBtn = Button(this).apply {
            setOnClickListener {
                startActivity(Intent(this@MainActivity, StandByActivity::class.java))
            }
        }

        standByLandBtn = Button(this).apply {
            setOnClickListener {
                val i = Intent(this@MainActivity, StandByActivity::class.java).apply {
                    putExtra("force_landscape", true)
                }
                startActivity(i)
            }
        }

        openDreamBtn = Button(this).apply {
            setOnClickListener {
                val isEn = QuoteData.isEnglish(this@MainActivity)
                try {
                    startActivity(Intent(Settings.ACTION_DREAM_SETTINGS))
                } catch (e: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        if (isEn) "Open Settings → Display → Screen saver." else "Buka Pengaturan → Tampilan → Screen saver.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        root.addView(titleTv)
        root.addView(subtitleTv)
        root.addView(previewIv)
        root.addView(prayerSummaryTv)
        root.addView(prayerDetailTv)
        root.addView(navRow)
        root.addView(liveWpBtn)
        root.addView(liveClockToggleBtn)
        root.addView(applyBtn)
        root.addView(saveBtn)
        root.addView(themeBtn)
        root.addView(timeTintBtn)
        root.addView(langBtn)
        root.addView(gpsBtn)
        root.addView(cityBtn)
        root.addView(autoBtn)
        root.addView(autoChargeBtn)
        root.addView(standByPreviewBtn)
        root.addView(standByLandBtn)
        root.addView(openDreamBtn)
        permHeaderTv = TextView(this).apply {
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(0xFFFCD34D.toInt())
            setPadding(0, 28, 0, 8)
        }

        notifSettingBtn = Button(this).apply {
            setOnClickListener {
                try {
                    val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                    }
                    startActivity(i)
                } catch (_: Exception) {
                    openAppDetails()
                }
            }
        }

        popupPermBtn = Button(this).apply {
            setOnClickListener {
                try {
                    // Direct shortcut for Xiaomi / Redmi / HyperOS "Other permissions"
                    val miui = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                        setClassName(
                            "com.miui.securitycenter",
                            "com.miui.permcenter.permissions.PermissionsEditorActivity"
                        )
                        putExtra("extra_pkgname", packageName)
                    }
                    startActivity(miui)
                } catch (_: Exception) {
                    openAppDetails()
                }
            }
        }

        overlayPermBtn = Button(this).apply {
            setOnClickListener {
                try {
                    val i = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(i)
                } catch (_: Exception) {
                    openAppDetails()
                }
            }
        }

        batterySettingBtn = Button(this).apply {
            setOnClickListener {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val i = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                            data = Uri.parse("package:$packageName")
                        }
                        startActivity(i)
                    } else {
                        openAppDetails()
                    }
                } catch (_: Exception) {
                    try {
                        startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    } catch (_: Exception) {
                        openAppDetails()
                    }
                }
            }
        }

        root.addView(saveSettingsBtn)
        root.addView(permHeaderTv)
        root.addView(notifSettingBtn)
        root.addView(popupPermBtn)
        root.addView(overlayPermBtn)
        root.addView(batterySettingBtn)

        scroll.addView(root)
        setContentView(scroll)
        render()

        if (QuoteData.isAutoChargeEnabled(this)) {
            ChargingMonitorService.start(this)
        }
        if (hasLocationPermission() && QuoteData.isAutoLocationEnabled(this)) {
            fetchDeviceLocation(silent = true)
        }
    }

    private fun openAppDetails() {
        try {
            val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(i)
        } catch (_: Exception) {
            val isEn = QuoteData.isEnglish(this)
            Toast.makeText(
                this,
                if (isEn) "Open Settings → Apps → Wallpaper Islami." else "Buka Pengaturan → Aplikasi → Wallpaper Islami.",
                Toast.LENGTH_LONG
            ).show()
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
                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchDeviceLocation(silent: Boolean = false) {
        val isEn = QuoteData.isEnglish(this)
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        var best: Location? = null
        for (p in providers) {
            try {
                if (lm.isProviderEnabled(p)) {
                    val loc = lm.getLastKnownLocation(p)
                    if (loc != null && (best == null || loc.time > best.time)) best = loc
                }
            } catch (_: Exception) {
            }
        }

        if (best != null) {
            resolveCityAndSave(best, silent)
            return
        }

        var handled = false
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (handled) return
                handled = true
                try { lm.removeUpdates(this) } catch (_: Exception) {}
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
            Toast.makeText(this, if (isEn) "Turn on GPS in phone settings first." else "Aktifkan GPS/Lokasi di pengaturan HP dulu.", Toast.LENGTH_SHORT).show()
        } else if (requested && !silent) {
            Toast.makeText(this, if (isEn) "Detecting current location..." else "Mencari lokasi saat ini...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resolveCityAndSave(location: Location, silent: Boolean) {
        val lat = location.latitude
        val lng = location.longitude
        Thread {
            var cityName = String.format(Locale.US, "%.2f, %.2f", lat, lng)
            try {
                val geocoder = Geocoder(this, Locale.getDefault())
                @Suppress("DEPRECATION")
                val list = geocoder.getFromLocation(lat, lng, 1)
                val addr = list?.firstOrNull()
                if (addr != null) {
                    cityName = addr.subAdminArea ?: addr.locality ?: addr.adminArea ?: cityName
                }
            } catch (_: Exception) {
            }
            QuoteData.saveAutoLocation(this, lat, lng, cityName)
            runOnUiThread {
                render()
                if (!silent) {
                    val isEn = QuoteData.isEnglish(this)
                    Toast.makeText(this, if (isEn) "Auto location: $cityName" else "Lokasi otomatis: $cityName", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun updatePrayerSummary() {
        val isEn = QuoteData.isEnglish(this)
        val city = QuoteData.getActiveCity(this)
        val info = PrayerTimeHelper.getNextPrayer(city, isEn)
        val modeTag = if (city.key == "auto") "GPS" else if (isEn) "Manual" else "Manual"
        val untilWord = if (isEn) "Until" else "Menuju"
        prayerSummaryTv.text = "${city.name} ($modeTag • ${city.tzLabel}) • $untilWord ${info.name} ${info.time} (-${info.countdownText})"
        prayerDetailTv.text = PrayerTimeHelper.prayerRowString(city, isEn)
    }

    private fun render() {
        val isEn = QuoteData.isEnglish(this)
        val q = QuoteData.quotes[QuoteData.getQuoteIndex(this)]
        val t = QuoteData.themes[QuoteData.getThemeIndex(this)]
        val c = QuoteData.getActiveCity(this)
        val useTint = QuoteData.isTimeTintEnabled(this)
        val autoOn = QuoteData.isAutoEnabled(this)
        val palette = QuoteData.getTimePalette(c.tzId)

        titleTv.text = "Wallpaper Islami v2.1"
        subtitleTv.text = if (isEn) {
            "Full HD Mosques • Time-of-Day Colors • GPS & Charging Mode"
        } else {
            "Masjid Full HD • Warna Ikut Jam • GPS & Mode Charge"
        }

        // Render preview at lightweight resolution (540x960) so UI stays instant
        val dm = resources.displayMetrics
        val isLand = dm.widthPixels > dm.heightPixels
        val previewBmp = WallpaperRenderer.renderBitmap(
            this, q, t, c, isEn, useTint,
            width = if (isLand) 960 else 540,
            height = if (isLand) 540 else 960
        )
        previewIv.setImageBitmap(previewBmp)

        prevBtn.text = if (isEn) "← Previous" else "← Sebelumnya"
        nextBtn.text = if (isEn) "Next →" else "Berikutnya →"
        liveWpBtn.text = if (isEn) "Set Live Wallpaper (All Phones)" else "Pasang Live Wallpaper (Cocok Semua HP)"
        val showLiveClock = QuoteData.isLiveShowClock(this)
        liveClockToggleBtn.text = if (showLiveClock) {
            if (isEn) "Live Layout: WITH SECOND CLOCK (Home Screen)" else "Tampilan Live: DENGAN JAM DETIK (Home Screen)"
        } else {
            if (isEn) "Live Layout: NO DOUBLE CLOCK (Clean Lock Screen)" else "Tampilan Live: TANPA JAM GANDA (Lock Screen Bersih)"
        }
        applyBtn.text = if (isEn) "Set Static Full HD Lock Screen Wallpaper" else "Pasang Jadi Wallpaper Full HD (Gambar Diam)"
        saveBtn.text = if (isEn) "Save Wallpaper to Gallery" else "Simpan Wallpaper ke Galeri"
        saveSettingsBtn.text = if (isEn) "Save Settings" else "Simpan Pengaturan"
        permHeaderTv.text = if (isEn) "Auto-Charging Permissions (One-Tap Setup)" else "Pintasan Izin Otomatis Saat Dicas"
        notifSettingBtn.text = if (isEn) "1. Enable All Notifications (Pop-up)" else "1. Aktifkan Notifikasi & Pop-up"
        popupPermBtn.text = if (isEn) "2. Other Permissions (Lock Screen & Background)" else "2. Izin Lain (Layar Kunci & Pop-up Latar)"
        overlayPermBtn.text = if (isEn) "3. Allow Display Over Other Apps" else "3. Izinkan Tampil di Atas Aplikasi Lain"
        batterySettingBtn.text = if (isEn) "4. Battery Saver → No Restrictions" else "4. Penghemat Baterai → Tidak Dibatasi"
        val themeName = if (isEn) t.nameEn else t.nameId
        themeBtn.text = if (isEn) "Wallpaper: $themeName" else "Wallpaper: $themeName"

        val tintLabel = if (isEn) palette.labelEn else palette.labelId
        timeTintBtn.text = if (useTint) {
            if (isEn) "Auto Time Color ($tintLabel): ON" else "Warna Ikut Jam ($tintLabel): AKTIF"
        } else {
            if (isEn) "Auto Time Color: OFF" else "Warna Ikut Jam: NONAKTIF"
        }

        langBtn.text = if (isEn) "Language / Bahasa: English (EN)" else "Bahasa / Language: Indonesia (ID)"
        gpsBtn.text = if (c.key == "auto") {
            if (isEn) "Refresh GPS Location (${c.name})" else "Perbarui Lokasi GPS (${c.name})"
        } else {
            if (isEn) "Detect Auto Location (GPS)" else "Deteksi Lokasi Otomatis (GPS)"
        }
        cityBtn.text = if (c.key == "auto") {
            if (isEn) "Or Pick City Manually" else "Atau Pilih Kota Manual"
        } else {
            if (isEn) "Manual City: ${c.name}" else "Kota Manual: ${c.name}"
        }
        autoBtn.text = if (autoOn) {
            if (isEn) "Auto-Change (6h): ON" else "Ganti Otomatis (6 Jam): AKTIF"
        } else {
            if (isEn) "Enable Auto-Change (6h)" else "Aktifkan Ganti Otomatis (6 Jam)"
        }
        val autoChargeOn = QuoteData.isAutoChargeEnabled(this)
        autoChargeBtn.text = if (autoChargeOn) {
            if (isEn) "Auto Charging Mode: ON" else "Otomatis Saat Dicas: AKTIF"
        } else {
            if (isEn) "Auto Charging Mode: OFF" else "Otomatis Saat Dicas: NONAKTIF"
        }
        standByPreviewBtn.text = if (isEn) "Open Charging Mode (Portrait / Auto)" else "Buka Mode Charge (Otomatis / Tegak)"
        standByLandBtn.text = if (isEn) "Open Charging Mode (Landscape StandBy)" else "Buka Mode Charge Lanskap (Meja)"
        openDreamBtn.text = if (isEn) "Set Screen Saver When Charging" else "Atur Screen Saver Saat Di-Charge"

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
