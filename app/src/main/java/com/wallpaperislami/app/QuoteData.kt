package com.wallpaperislami.app

import android.content.Context
import android.graphics.Color
import java.util.Calendar
import java.util.TimeZone

data class QuoteItem(
    val id: String,
    val labelId: String,
    val labelEn: String,
    val arabic: String,
    val translationId: String,
    val translationEn: String,
    val sourceId: String,
    val sourceEn: String
)

data class WallTheme(
    val id: String,
    val nameId: String,
    val nameEn: String,
    val drawableRes: Int?, // null = minimalist gradient
    val topColor: Int,
    val midColor: Int,
    val bottomColor: Int,
    val textColor: Int,
    val accentColor: Int
)

data class TimePalette(
    val id: String,
    val labelId: String,
    val labelEn: String,
    val topColor: Int,
    val midColor: Int,
    val bottomColor: Int,
    val accentColor: Int,
    val scrimAlpha: Int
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
            labelId = "AL-QUR'AN",
            labelEn = "AL-QURAN",
            arabic = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            translationId = "Karena sesungguhnya sesudah kesulitan itu ada kemudahan, sesungguhnya sesudah kesulitan itu ada kemudahan.",
            translationEn = "For indeed, with hardship comes ease. Indeed, with hardship comes ease.",
            sourceId = "QS. Al-Insyirah [94]: 5-6",
            sourceEn = "Quran 94:5-6 (Al-Inshirah)"
        ),
        QuoteItem(
            id = "q2",
            labelId = "AL-QUR'AN",
            labelEn = "AL-QURAN",
            arabic = "الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            translationId = "(Yaitu) orang-orang yang beriman dan hati mereka menjadi tenteram dengan mengingat Allah. Ingatlah, hanya dengan mengingat Allah hati menjadi tenteram.",
            translationEn = "Those who have believed and whose hearts are assured by the remembrance of Allah. Unquestionably, by the remembrance of Allah hearts are assured.",
            sourceId = "QS. Ar-Ra'd [13]: 28",
            sourceEn = "Quran 13:28 (Ar-Ra'd)"
        ),
        QuoteItem(
            id = "q3",
            labelId = "AL-QUR'AN",
            labelEn = "AL-QURAN",
            arabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            translationId = "Allah tidak membebani seseorang melainkan sesuai dengan kesanggupannya.",
            translationEn = "Allah does not charge a soul except within its capacity.",
            sourceId = "QS. Al-Baqarah [2]: 286",
            sourceEn = "Quran 2:286 (Al-Baqarah)"
        ),
        QuoteItem(
            id = "q4",
            labelId = "AL-QUR'AN",
            labelEn = "AL-QURAN",
            arabic = "يُرِيدُ اللَّهُ بِكُمُ الْيُسْرَ وَلَا يُرِيدُ بِكُمُ الْعُسْرَ",
            translationId = "Allah menghendaki kemudahan bagimu dan tidak menghendaki kesukaran.",
            translationEn = "Allah intends for you ease and does not intend for you hardship.",
            sourceId = "QS. Al-Baqarah [2]: 185",
            sourceEn = "Quran 2:185 (Al-Baqarah)"
        ),
        QuoteItem(
            id = "q5",
            labelId = "AL-QUR'AN",
            labelEn = "AL-QURAN",
            arabic = "وَعَلَى اللَّهِ فَتَوَكَّلُوا إِن كُنتُم مُّؤْمِنِينَ",
            translationId = "Dan hanya kepada Allah hendaknya kamu bertawakal, jika kamu benar-benar orang yang beriman.",
            translationEn = "And upon Allah rely, if you should be believers.",
            sourceId = "QS. Al-Ma'idah [5]: 23",
            sourceEn = "Quran 5:23 (Al-Ma'idah)"
        ),
        QuoteItem(
            id = "h1",
            labelId = "HADITS",
            labelEn = "HADITH",
            arabic = "يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا",
            translationId = "Permudahlah dan jangan mempersulit, berilah kabar gembira dan jangan membuat orang lari (dari agama).",
            translationEn = "Make things easy and do not make them difficult; give glad tidings and do not repel people.",
            sourceId = "HR. Bukhari & Muslim",
            sourceEn = "Sahih al-Bukhari & Muslim"
        ),
        QuoteItem(
            id = "h2",
            labelId = "HADITS",
            labelEn = "HADITH",
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            translationId = "Senyummu di depan saudaramu adalah sedekah.",
            translationEn = "Your smile in the face of your brother is charity.",
            sourceId = "HR. Tirmidzi",
            sourceEn = "Jami' at-Tirmidhi"
        ),
        QuoteItem(
            id = "h3",
            labelId = "HADITS",
            labelEn = "HADITH",
            arabic = "لَيْسَ الْمُؤْمِنُ بِالطَّعَّانِ وَلَا اللَّعَّانِ وَلَا الْفَاحِشِ وَلَا الْبَذِيءِ",
            translationId = "Seorang mukmin bukanlah penutur cela, pelaknat, berkata keji, atau kasar.",
            translationEn = "A believer is not a slanderer, nor one who curses, nor obscene, nor vulgar.",
            sourceId = "HR. Al-Bukhari",
            sourceEn = "Sahih al-Bukhari"
        )
    )

    val themes = listOf(
        WallTheme("mekkah", "Mekkah (Ka'bah)", "Makkah (Kaaba)", R.drawable.wp_mekkah, Color.parseColor("#0B1A2E"), Color.parseColor("#162F4A"), Color.parseColor("#070F1A"), Color.parseColor("#F8FAFC"), Color.parseColor("#FCD34D")),
        WallTheme("nabawi", "Masjid Nabawi", "Masjid an-Nabawi", R.drawable.wp_nabawi, Color.parseColor("#112623"), Color.parseColor("#1E3E39"), Color.parseColor("#091614"), Color.parseColor("#F8FAFC"), Color.parseColor("#6EE7B7")),
        WallTheme("alaqsa", "Masjid Al-Aqsa", "Masjid al-Aqsa", R.drawable.wp_alaqsa, Color.parseColor("#1C2233"), Color.parseColor("#3B3126"), Color.parseColor("#0E131D"), Color.parseColor("#F8FAFC"), Color.parseColor("#FBBF24")),
        WallTheme("istiqlal", "Masjid Istiqlal", "Istiqlal Mosque", R.drawable.wp_istiqlal, Color.parseColor("#0D1F3A"), Color.parseColor("#1A355B"), Color.parseColor("#081224"), Color.parseColor("#F8FAFC"), Color.parseColor("#93C5FD")),
        WallTheme("minimal", "Minimalis Gradasi", "Minimalist Gradient", null, Color.parseColor("#071E1A"), Color.parseColor("#0D3B32"), Color.parseColor("#041210"), Color.parseColor("#F1F7F5"), Color.parseColor("#6EE7B7"))
    )

    val cities = listOf(
        CitySchedule("brebes", "Kab. Brebes", "WIB", "Asia/Jakarta", "04:02", "11:45", "15:11", "18:00", "19:16"),
        CitySchedule("jakarta", "Jakarta", "WIB", "Asia/Jakarta", "04:13", "11:54", "15:20", "18:08", "19:23"),
        CitySchedule("makassar", "Makassar", "WITA", "Asia/Makassar", "04:24", "12:03", "15:29", "18:16", "19:31"),
        CitySchedule("jayapura", "Jayapura", "WIT", "Asia/Jayapura", "04:05", "11:38", "15:04", "17:46", "19:01")
    )

    fun getTimePalette(tzId: String): TimePalette {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(tzId))
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..6 -> TimePalette(
                id = "dawn",
                labelId = "Fajar",
                labelEn = "Dawn",
                topColor = Color.parseColor("#171936"),
                midColor = Color.parseColor("#2B3A67"),
                bottomColor = Color.parseColor("#0F172A"),
                accentColor = Color.parseColor("#C4B5FD"),
                scrimAlpha = 148
            )
            in 7..14 -> TimePalette(
                id = "day",
                labelId = "Siang",
                labelEn = "Day",
                topColor = Color.parseColor("#0A3230"),
                midColor = Color.parseColor("#115E59"),
                bottomColor = Color.parseColor("#06201E"),
                accentColor = Color.parseColor("#6EE7B7"),
                scrimAlpha = 132
            )
            in 15..17 -> TimePalette(
                id = "sunset",
                labelId = "Senja",
                labelEn = "Sunset",
                topColor = Color.parseColor("#2D1810"),
                midColor = Color.parseColor("#6B3B22"),
                bottomColor = Color.parseColor("#1A0F0A"),
                accentColor = Color.parseColor("#FDBA74"),
                scrimAlpha = 148
            )
            else -> TimePalette(
                id = "night",
                labelId = "Malam",
                labelEn = "Night",
                topColor = Color.parseColor("#060D1E"),
                midColor = Color.parseColor("#0E1D38"),
                bottomColor = Color.parseColor("#04070E"),
                accentColor = Color.parseColor("#93C5FD"),
                scrimAlpha = 165
            )
        }
    }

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

    fun isEnglish(context: Context): Boolean = getPrefs(context).getString("lang", "id") == "en"
    fun toggleLanguage(context: Context) {
        val next = if (isEnglish(context)) "id" else "en"
        getPrefs(context).edit().putString("lang", next).apply()
    }

    fun isTimeTintEnabled(context: Context): Boolean = getPrefs(context).getBoolean("time_tint_enabled", true)
    fun setTimeTintEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean("time_tint_enabled", enabled).apply()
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
            val name = prefs.getString("gps_city_name", "GPS") ?: "GPS"
            PrayerCalculator.calculateToday(lat, lng, name)
        } else {
            cities[getCityIndex(context)]
        }
    }

    fun isAutoEnabled(context: Context): Boolean = getPrefs(context).getBoolean("auto_enabled", false)
    fun setAutoEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean("auto_enabled", enabled).apply()
    }

    fun isAutoChargeEnabled(context: Context): Boolean = getPrefs(context).getBoolean("auto_charge_enabled", true)
    fun setAutoChargeEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean("auto_charge_enabled", enabled).apply()
    }

    fun isLiveShowClock(context: Context): Boolean = getPrefs(context).getBoolean("live_show_clock", false)
    fun setLiveShowClock(context: Context, show: Boolean) {
        getPrefs(context).edit().putBoolean("live_show_clock", show).apply()
    }

}
