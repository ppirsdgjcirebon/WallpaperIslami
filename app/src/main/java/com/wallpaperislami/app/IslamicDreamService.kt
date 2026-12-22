package com.wallpaperislami.app

import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService

class IslamicDreamService : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var helper: StandByViewHelper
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
        setContentView(helper.buildRoot(helper.isLandscape()))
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
