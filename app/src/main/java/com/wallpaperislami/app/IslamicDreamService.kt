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

    private fun resolveIsLandscape(w: Int = 0, h: Int = 0): Boolean {
        return if (w > 0 && h > 0) {
            w > h
        } else {
            val dm = resources.displayMetrics
            dm.widthPixels > dm.heightPixels
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        helper = StandByViewHelper(this)
        currentIsLandscape = resolveIsLandscape()
        mountView(currentIsLandscape)
    }

    private fun mountView(isLand: Boolean) {
        currentIsLandscape = isLand
        val view = helper.buildRoot(isLand)
        view.addOnLayoutChangeListener { v, left, top, right, bottom, _, _, _, _ ->
            val realLand = resolveIsLandscape(right - left, bottom - top)
            if (realLand != currentIsLandscape) {
                v.post { mountView(realLand) }
            }
        }
        setContentView(view)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val isLand = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE || resolveIsLandscape()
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
