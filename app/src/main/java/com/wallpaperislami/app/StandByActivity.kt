package com.wallpaperislami.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity

class StandByActivity : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var helper: StandByViewHelper
    private var currentIsLandscape = false
    private var layoutWatcher: View? = null

    private val ticker = object : Runnable {
        override fun run() {
            helper.updateTick()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        val forceLand = intent.getBooleanExtra("force_landscape", false)
        if (forceLand) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }

        helper = StandByViewHelper(this)
        val dm = resources.displayMetrics
        currentIsLandscape = forceLand || dm.widthPixels > dm.heightPixels
        rebuildUi(currentIsLandscape)
    }

    private fun rebuildUi(isLand: Boolean) {
        currentIsLandscape = isLand
        val view = helper.buildRoot(
            isLandscape = isLand,
            onTapRotate = {
                val target = if (currentIsLandscape) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                }
                requestedOrientation = target
                rebuildUi(!currentIsLandscape)
            },
            onTapExit = { finish() }
        )
        view.addOnLayoutChangeListener { v, left, top, right, bottom, _, _, _, _ ->
            val w = right - left
            val h = bottom - top
            if (w > 0 && h > 0) {
                val realLand = w > h
                if (realLand != currentIsLandscape) {
                    v.post { rebuildUi(realLand) }
                }
            }
        }
        layoutWatcher = view
        setContentView(view)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val dm = resources.displayMetrics
        val isLand = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE || dm.widthPixels > dm.heightPixels
        if (isLand != currentIsLandscape) {
            rebuildUi(isLand)
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        super.onPause()
    }
}
