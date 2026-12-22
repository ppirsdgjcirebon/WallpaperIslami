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
        currentIsLandscape = helper.isLandscape()
        setContentView(helper.buildRoot(currentIsLandscape))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val isLand = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (isLand != currentIsLandscape) {
            currentIsLandscape = isLand
            setContentView(helper.buildRoot(currentIsLandscape))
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
