package com.wallpaperislami.app

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class NextPrayerInfo(
    val name: String,
    val time: String,
    val countdownText: String,
    val currentClockText: String,
    val currentClockFullText: String,
    val dateText: String
)

object PrayerTimeHelper {
    private val daysId = arrayOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    private val daysEn = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    private val monthsId = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
    private val monthsEn = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private fun toSeconds(hhmm: String): Int {
        val parts = hhmm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 3600 + m * 60
    }

    fun prayerRowString(city: CitySchedule, isEnglish: Boolean): String {
        return if (isEnglish) {
            "Fajr ${city.subuh}  •  Dhuhr ${city.dzuhur}  •  Asr ${city.ashar}  •  Maghrib ${city.maghrib}  •  Isha ${city.isya}"
        } else {
            "Subuh ${city.subuh}  •  Dzuhur ${city.dzuhur}  •  Ashar ${city.ashar}  •  Maghrib ${city.maghrib}  •  Isya ${city.isya}"
        }
    }

    fun getNextPrayer(city: CitySchedule, isEnglish: Boolean = false): NextPrayerInfo {
        val tz = TimeZone.getTimeZone(city.tzId)
        val cal = Calendar.getInstance(tz)
        val nowHour = cal.get(Calendar.HOUR_OF_DAY)
        val nowMin = cal.get(Calendar.MINUTE)
        val nowSecPart = cal.get(Calendar.SECOND)
        val nowSec = nowHour * 3600 + nowMin * 60 + nowSecPart

        val list = if (isEnglish) {
            listOf(
                "Fajr" to city.subuh,
                "Dhuhr" to city.dzuhur,
                "Asr" to city.ashar,
                "Maghrib" to city.maghrib,
                "Isha" to city.isya
            )
        } else {
            listOf(
                "Subuh" to city.subuh,
                "Dzuhur" to city.dzuhur,
                "Ashar" to city.ashar,
                "Maghrib" to city.maghrib,
                "Isya" to city.isya
            )
        }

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

        val clock = String.format(Locale.US, "%02d:%02d", nowHour, nowMin)
        val clockFull = String.format(Locale.US, "%02d:%02d:%02d", nowHour, nowMin, nowSecPart)
        val dayName = (if (isEnglish) daysEn else daysId)[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val monthName = (if (isEnglish) monthsEn else monthsId)[cal.get(Calendar.MONTH)]
        val dateStr = "$dayName, ${cal.get(Calendar.DAY_OF_MONTH)} $monthName ${cal.get(Calendar.YEAR)} • ${city.tzLabel}"

        return NextPrayerInfo(
            name = chosen.first,
            time = chosen.second,
            countdownText = countdown,
            currentClockText = clock,
            currentClockFullText = clockFull,
            dateText = dateStr
        )
    }
}
