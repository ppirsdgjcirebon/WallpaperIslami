package com.wallpaperislami.app

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class NextPrayerInfo(
    val name: String,
    val time: String,
    val countdownText: String,
    val currentClockText: String,
    val dateText: String
)

object PrayerTimeHelper {
    private val days = arrayOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    private val months = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private fun toSeconds(hhmm: String): Int {
        val parts = hhmm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 3600 + m * 60
    }

    fun getNextPrayer(city: CitySchedule): NextPrayerInfo {
        val tz = TimeZone.getTimeZone(city.tzId)
        val cal = Calendar.getInstance(tz)
        val nowSec = cal.get(Calendar.HOUR_OF_DAY) * 3600 +
            cal.get(Calendar.MINUTE) * 60 +
            cal.get(Calendar.SECOND)

        val list = listOf(
            "Subuh" to city.subuh,
            "Dzuhur" to city.dzuhur,
            "Ashar" to city.ashar,
            "Maghrib" to city.maghrib,
            "Isya" to city.isya
        )

        var chosen = list[0]
        var targetSec = toSeconds(chosen.second) + 86400
        for (item in list) {
            val sec = toSeconds(item.second)
            if (sec > nowSec) {
                chosen = item
                targetSec = sec
                break
            }
        }

        val diff = (targetSec - nowSec).coerceAtLeast(0)
        val hh = diff / 3600
        val mm = (diff % 3600) / 60
        val ss = diff % 60
        val countdown = String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)

        val clock = String.format(
            Locale.US,
            "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
        val dayName = days[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val monthName = months[cal.get(Calendar.MONTH)]
        val dateStr = "$dayName, ${cal.get(Calendar.DAY_OF_MONTH)} $monthName ${cal.get(Calendar.YEAR)} • ${city.tzLabel}"

        return NextPrayerInfo(
            name = chosen.first,
            time = chosen.second,
            countdownText = countdown,
            currentClockText = clock,
            dateText = dateStr
        )
    }
}
