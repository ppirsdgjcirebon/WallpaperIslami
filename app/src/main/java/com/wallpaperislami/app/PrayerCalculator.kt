package com.wallpaperislami.app

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerCalculator {
    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = Math.toRadians(((357.529 + 0.98560028 * d) % 360.0 + 360.0) % 360.0)
        val q = ((280.459 + 0.98564736 * d) % 360.0 + 360.0) % 360.0
        val lDeg = ((q + 1.915 * sin(g) + 0.020 * sin(2.0 * g)) % 360.0 + 360.0) % 360.0
        val l = Math.toRadians(lDeg)
        val e = Math.toRadians(23.439 - 0.00000036 * d)

        var ra = Math.toDegrees(atan2(cos(e) * sin(l), cos(l))) / 15.0
        ra = (ra + 24.0) % 24.0
        val decl = Math.toDegrees(kotlin.math.asin(sin(e) * sin(l)))

        var eqt = q / 15.0 - ra
        if (eqt > 12.0) eqt -= 24.0
        if (eqt < -12.0) eqt += 24.0
        return decl to eqt
    }

    fun calculateForDate(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lng: Double,
        tzOffsetHours: Double,
        cityName: String,
        tzLabel: String,
        tzId: String,
        ihtiyatMin: Double = 2.0
    ): CitySchedule {
        val jd = julianDay(year, month, day) - lng / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd + 0.5)
        val noon = 12.0 + tzOffsetHours - lng / 15.0 - eqt

        fun hourAngle(angleDeg: Double): Double {
            val num = sin(Math.toRadians(angleDeg)) - sin(Math.toRadians(lat)) * sin(Math.toRadians(decl))
            val den = cos(Math.toRadians(lat)) * cos(Math.toRadians(decl))
            val cosHa = (num / den).coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(cosHa)) / 15.0
        }

        // Shafi'i Ashar shadow factor = 1
        val asrAlt = Math.toDegrees(atan(1.0 / (1.0 + tan(Math.toRadians(abs(lat - decl))))))

        val subuh = noon - hourAngle(-20.0)
        val dzuhur = noon
        val ashar = noon + hourAngle(asrAlt)
        val maghrib = noon + hourAngle(-0.833)
        val isya = noon + hourAngle(-18.0)

        fun fmt(hours: Double): String {
            val rawMin = ceil(hours * 60.0 + ihtiyatMin).toInt()
            val totalMin = ((rawMin % 1440) + 1440) % 1440
            return String.format(Locale.US, "%02d:%02d", totalMin / 60, totalMin % 60)
        }

        return CitySchedule(
            key = "auto",
            name = cityName,
            tzLabel = tzLabel,
            tzId = tzId,
            subuh = fmt(subuh),
            dzuhur = fmt(dzuhur),
            ashar = fmt(ashar),
            maghrib = fmt(maghrib),
            isya = fmt(isya)
        )
    }

    fun calculateToday(lat: Double, lng: Double, cityName: String): CitySchedule {
        val tz = TimeZone.getDefault()
        val cal = Calendar.getInstance(tz)
        val offsetHours = tz.getOffset(cal.timeInMillis) / 3600000.0
        val tzLabel = when (offsetHours.toInt()) {
            7 -> "WIB"
            8 -> "WITA"
            9 -> "WIT"
            else -> tz.getDisplayName(false, TimeZone.SHORT)
        }
        return calculateForDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            lat = lat,
            lng = lng,
            tzOffsetHours = offsetHours,
            cityName = cityName,
            tzLabel = tzLabel,
            tzId = tz.id
        )
    }
}
