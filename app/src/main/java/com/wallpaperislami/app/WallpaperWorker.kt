package com.wallpaperislami.app

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class WallpaperWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {

    override fun doWork(): Result {
        val nextIdx = QuoteData.getQuoteIndex(applicationContext) + 1
        QuoteData.setQuoteIndex(applicationContext, nextIdx)
        val quote = QuoteData.quotes[QuoteData.getQuoteIndex(applicationContext)]
        val theme = QuoteData.themes[QuoteData.getThemeIndex(applicationContext)]
        val city = QuoteData.getActiveCity(applicationContext)
        val isEn = QuoteData.isEnglish(applicationContext)
        val useTint = QuoteData.isTimeTintEnabled(applicationContext)

        val ok = WallpaperRenderer.applyLockScreenWallpaper(applicationContext, quote, theme, city, isEn, useTint)
        return if (ok) Result.success() else Result.retry()
    }

    companion object {
        private const val WORK_NAME = "auto_islamic_wallpaper"

        fun schedule(context: Context, hours: Long = 6) {
            val req = PeriodicWorkRequestBuilder<WallpaperWorker>(hours, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                req
            )
            QuoteData.setAutoEnabled(context, true)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
            QuoteData.setAutoEnabled(context, false)
        }
    }
}
