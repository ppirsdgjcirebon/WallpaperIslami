package com.wallpaperislami.app

import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService

class IslamicDreamService : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var helper: StandByViewHelper
    private var currentIsLandscape = false

    private val ticker = object : Runnable {
        override fun run() {
            helper.updateTick()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        helper = StandByViewHelper(this)
        val dm = resources.displayMetrics
        currentIsLandscape = dm.widthPixels > dm.heightPixels
        mountView(currentIsLandscape)
    }

    private fun mountView(isLand: Boolean) {
        currentIsLandscape = isLand
        val view = helper.buildRoot(isLand)
        view.addOnLayoutChangeListener { v, left, top, right, bottom, _, _, _, _ ->
            val w = right - left
            val h = bottom - top
            if (w > 0 && h > 0) {
                val realLand = w > h
                if (realLand != currentIsLandscape) {
                    v.post { mountView(realLand) }
                }
            }
        }
        setContentView(view)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val dm = resources.displayMetrics
        val isLand = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE || dm.widthPixels > dm.heightPixels
        if (isLand != currentIsLandscape) {
            mountView(isLand)
        }
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        handler.post(ticker)
    }

    override fun onDreamingStopped() {
        handler.removeCallbacks(ticker)
        super.onDreamingStopped()
    }
}
