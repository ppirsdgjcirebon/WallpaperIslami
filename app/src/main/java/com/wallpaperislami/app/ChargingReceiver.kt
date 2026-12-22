package com.wallpaperislami.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class ChargingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_POWER_CONNECTED) return
        if (!QuoteData.isAutoChargeEnabled(context)) return
        triggerChargingScreen(context)
    }

    companion object {
        fun triggerChargingScreen(context: Context) {
            val standByIntent = Intent(context, StandByActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                1001,
                standByIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val channelId = "charging_mode_channel"
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ch = NotificationChannel(
                    channelId,
                    "Mode Charge Islami",
                    NotificationManager.IMPORTANCE_HIGH
                )
                nm.createNotificationChannel(ch)
            }

            val isEn = QuoteData.isEnglish(context)
            val city = QuoteData.getActiveCity(context)
            val info = PrayerTimeHelper.getNextPrayer(city, isEn)
            val notif = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(if (isEn) "⚡ Charging Mode Ready" else "⚡ Mode Charge Siap")
                .setContentText(
                    if (isEn) "${info.currentClockText} • Until ${info.name} (${info.time}) • Tap to open"
                    else "${info.currentClockText} • Menuju ${info.name} (${info.time}) • Ketuk untuk buka"
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setFullScreenIntent(pendingIntent, true)
                .build()

            try { nm.notify(1001, notif) } catch (_: Exception) {}
            try { context.startActivity(standByIntent) } catch (_: Exception) {}
        }
    }
}
