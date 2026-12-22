package com.wallpaperislami.app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class StandByActivity : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var helper: StandByViewHelper
    private val ticker = object : Runnable {
        override fun run() {
            helper.updateTick()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        helper = StandByViewHelper(this)
        setContentView(helper.buildRoot(helper.isLandscape()) { finish() })
        Toast.makeText(this, "Ketuk layar untuk kembali • Putar HP untuk lanskap", Toast.LENGTH_SHORT).show()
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
