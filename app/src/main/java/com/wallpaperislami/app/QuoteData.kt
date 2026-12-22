package com.wallpaperislami.app

import android.content.Context
import android.graphics.Color

data class QuoteItem(
    val id: String,
    val label: String,
    val arabic: String,
    val translation: String,
    val source: String
)

data class WallTheme(
    val id: String,
    val name: String,
    val topColor: Int,
    val midColor: Int,
    val bottomColor: Int,
    val textColor: Int,
    val accentColor: Int
)

data class CitySchedule(
    val key: String,
    val name: String,
    val tzLabel: String,
    val tzId: String,
    val subuh: String,
    val dzuhur: String,
    val ashar: String,
    val maghrib: String,
    val isya: String
)

object QuoteData {
    val quotes = listOf(
        QuoteItem(
            id = "q1",
            label = "AL-QUR'AN",
            arabic = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            translation = "Karena sesungguhnya sesudah kesulitan itu ada kemudahan, sesungguhnya sesudah kesulitan itu ada kemudahan.",
            source = "QS. Al-Insyirah [94]: 5-6"
        ),
        QuoteItem(
            id = "q2",
            label = "AL-QUR'AN",
            arabic = "الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            translation = "(Yaitu) orang-orang yang beriman dan hati mereka menjadi tenteram dengan mengingat Allah. Ingatlah, hanya dengan mengingat Allah hati menjadi tenteram.",
            source = "QS. Ar-Ra'd [13]: 28"
        ),
        QuoteItem(
            id = "q3",
            label = "AL-QUR'AN",
            arabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            translation = "Allah tidak membebani seseorang melainkan sesuai dengan kesanggupannya.",
            source = "QS. Al-Baqarah [2]: 286"
        ),
        QuoteItem(
            id = "q4",
            label = "AL-QUR'AN",
            arabic = "يُرِيدُ اللَّهُ بِكُمُ الْيُسْرَ وَلَا يُرِيدُ بِكُمُ الْعُسْرَ",
            translation = "Allah menghendaki kemudahan bagimu dan tidak menghendaki kesukaran.",
            source = "QS. Al-Baqarah [2]: 185"
        ),
        QuoteItem(
            id = "q5",
            label = "AL-QUR'AN",
            arabic = "وَعَلَى اللَّهِ فَتَوَكَّلُوا إِن كُنتُم مُّؤْمِنِينَ",
            translation = "Dan hanya kepada Allah hendaknya kamu bertawakal, jika kamu benar-benar orang yang beriman.",
            source = "QS. Al-Ma'idah [5]: 23"
        ),
        QuoteItem(
            id = "h1",
            label = "HADITS",
            arabic = "يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا",
            translation = "Permudahlah dan jangan mempersulit, berilah kabar gembira dan jangan membuat orang lari (dari agama).",
            source = "HR. Bukhari & Muslim"
        ),
        QuoteItem(
            id = "h2",
            label = "HADITS",
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            translation = "Senyummu di depan saudaramu adalah sedekah.",
            source = "HR. Tirmidzi"
        ),
        QuoteItem(
            id = "h3",
            label = "HADITS",
            arabic = "لَيْسَ الْمُؤْمِنُ بِالطَّعَّانِ وَلَا اللَّعَّانِ وَلَا الْفَاحِشِ وَلَا الْبَذِيءِ",
            translation = "Seorang mukmin bukanlah penutur cela, pelaknat, berkata keji, atau kasar.",
            source = "HR. Al-Bukhari"
        )
    )

    val themes = listOf(
        WallTheme("emerald", "Malam Zamrud", Color.parseColor("#071E1A"), Color.parseColor("#0D3B32"), Color.parseColor("#041210"), Color.parseColor("#F1F7F5"), Color.parseColor("#6EE7B7")),
        WallTheme("dawn", "Fajar Biru", Color.parseColor("#0C1F35"), Color.parseColor("#1D4068"), Color.parseColor("#0A1626"), Color.parseColor("#F0F6FC"), Color.parseColor("#93C5FD")),
        WallTheme("dusk", "Senja Hangat", Color.parseColor("#271812"), Color.parseColor("#6B3B26"), Color.parseColor("#1D120E"), Color.parseColor("#FDF6F0"), Color.parseColor("#FDBA74")),
        WallTheme("cream", "Krem Minimalis", Color.parseColor("#F7F3EB"), Color.parseColor("#EBE2D2"), Color.parseColor("#DFD3BE"), Color.parseColor("#1F2924"), Color.parseColor("#2F6F5E")),
        WallTheme("obsidian", "Hitam Emas", Color.parseColor("#111111"), Color.parseColor("#1D1B16"), Color.parseColor("#070707"), Color.parseColor("#F5F1E6"), Color.parseColor("#D9B56C"))
    )

    val cities = listOf(
        CitySchedule("brebes", "Kab. Brebes", "WIB", "Asia/Jakarta", "04:02", "11:45", "15:11", "18:00", "19:16"),
        CitySchedule("jakarta", "Jakarta", "WIB", "Asia/Jakarta", "04:13", "11:54", "15:20", "18:08", "19:23"),
        CitySchedule("makassar", "Makassar", "WITA", "Asia/Makassar", "04:24", "12:03", "15:29", "18:16", "19:31"),
        CitySchedule("jayapura", "Jayapura", "WIT", "Asia/Jayapura", "04:05", "11:38", "15:04", "17:46", "19:01")
    )

    private const val PREF_NAME = "wallpaper_islami_prefs"

    fun getPrefs(context: Context) = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getQuoteIndex(context: Context): Int = getPrefs(context).getInt("quote_idx", 0) % quotes.size
    fun setQuoteIndex(context: Context, idx: Int) {
        val safe = ((idx % quotes.size) + quotes.size) % quotes.size
        getPrefs(context).edit().putInt("quote_idx", safe).apply()
    }

    fun getThemeIndex(context: Context): Int = getPrefs(context).getInt("theme_idx", 0) % themes.size
    fun setThemeIndex(context: Context, idx: Int) {
        val safe = ((idx % themes.size) + themes.size) % themes.size
        getPrefs(context).edit().putInt("theme_idx", safe).apply()
    }

    fun getCityIndex(context: Context): Int = getPrefs(context).getInt("city_idx", 0) % cities.size
    fun setCityIndex(context: Context, idx: Int) {
        val safe = ((idx % cities.size) + cities.size) % cities.size
        getPrefs(context).edit()
            .putInt("city_idx", safe)
            .putBoolean("use_auto_location", false)
            .apply()
    }

    fun isAutoLocationEnabled(context: Context): Boolean = getPrefs(context).getBoolean("use_auto_location", true)

    fun saveAutoLocation(context: Context, lat: Double, lng: Double, cityName: String) {
        getPrefs(context).edit()
            .putBoolean("use_auto_location", true)
            .putBoolean("has_gps", true)
            .putFloat("gps_lat", lat.toFloat())
            .putFloat("gps_lng", lng.toFloat())
            .putString("gps_city_name", cityName)
            .apply()
    }

    fun getActiveCity(context: Context): CitySchedule {
        val prefs = getPrefs(context)
        val useAuto = prefs.getBoolean("use_auto_location", true)
        val hasGps = prefs.getBoolean("has_gps", false)
        return if (useAuto && hasGps) {
            val lat = prefs.getFloat("gps_lat", -6.87f).toDouble()
            val lng = prefs.getFloat("gps_lng", 109.04f).toDouble()
            val name = prefs.getString("gps_city_name", "Lokasi GPS") ?: "Lokasi GPS"
            PrayerCalculator.calculateToday(lat, lng, name)
        } else {
            cities[getCityIndex(context)]
        }
    }

    fun isAutoEnabled(context: Context): Boolean = getPrefs(context).getBoolean("auto_enabled", false)
    fun setAutoEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean("auto_enabled", enabled).apply()
    }
}
