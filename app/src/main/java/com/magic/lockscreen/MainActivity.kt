package com.magic.lockscreen

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class MainActivity : AppCompatActivity() {

    private var operation: String? = null // "+" or "-"
    private var presetMinutes: Int = 0
    private var delaySeconds: Int = 3

    // For detecting long press to open settings
    private var longPressHandler = Handler(Looper.getMainLooper())
    private var isLongPressing = false
    private val longPressRunnable = Runnable {
        if (isLongPressing) {
            openSettings()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make fullscreen before setting content view
        setupFullscreen()

        setContentView(R.layout.activity_main)

        loadPreferences()
        setupKeypad()
        setupLongPressDetection()
    }

    override fun onResume() {
        super.onResume()
        loadPreferences()
        hideSystemUI()
        // Reset operation when returning to this screen
        operation = null
    }

    private fun setupFullscreen() {
        // Make the app truly fullscreen - hide status bar and navigation bar
        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        // For Android 11+ (API 30+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            // Handle display cutout
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
            )
        }
    }

    private fun hideSystemUI() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
            )
        }
    }

    private fun loadPreferences() {
        val prefs = getSharedPreferences("magic_lock", MODE_PRIVATE)
        presetMinutes = prefs.getInt("preset_minutes", 0)
        delaySeconds = prefs.getInt("delay_seconds", 3)
    }

    private fun setupKeypad() {
        // Number keys 0-9
        val keys = listOf(
            R.id.key0 to 0,
            R.id.key1 to 1,
            R.id.key2 to 2,
            R.id.key3 to 3,
            R.id.key4 to 4,
            R.id.key5 to 5,
            R.id.key6 to 6,
            R.id.key7 to 7,
            R.id.key8 to 8,
            R.id.key9 to 9
        )

        for ((keyId, number) in keys) {
            findViewById<TextView>(keyId).setOnClickListener {
                onNumberPressed(number)
            }
        }

        // Operator keys
        findViewById<TextView>(R.id.keyPlus).setOnClickListener {
            operation = "+"
        }

        findViewById<TextView>(R.id.keyMinus).setOnClickListener {
            operation = "-"
        }
    }

    private fun setupLongPressDetection() {
        // Use key5 (center) for long press to settings
        val centerArea = findViewById<TextView>(R.id.key5)

        centerArea.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    isLongPressing = true
                    longPressHandler.postDelayed(longPressRunnable, 5000) // 5 seconds
                    false // Return false to allow click to still work
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    isLongPressing = false
                    longPressHandler.removeCallbacks(longPressRunnable)
                    false
                }
                else -> false
            }
        }
    }

    private fun onNumberPressed(number: Int) {
        // If no operation selected, default to + (add time)
        if (operation == null) {
            operation = "+"
        }

        // Calculate total minutes to adjust
        val totalMinutes = presetMinutes + number

        // Pass data to LockScreen
        val intent = Intent(this, LockScreenActivity::class.java).apply {
            putExtra("operation", operation)
            putExtra("minutes", totalMinutes)
            putExtra("delay_seconds", delaySeconds)
        }
        startActivity(intent)

        // Reset for next time
        operation = null

        // No animation for transition - should look seamless
        overridePendingTransition(0, 0)
    }

    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Disable back button - this is a magic trick app!
        // Do nothing
    }
}
