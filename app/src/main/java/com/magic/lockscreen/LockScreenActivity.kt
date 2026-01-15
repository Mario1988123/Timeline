package com.magic.lockscreen

import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class LockScreenActivity : AppCompatActivity() {

    private lateinit var timeText: TextView
    private lateinit var dateText: TextView
    private lateinit var wallpaperImage: ImageView

    private var operation: String = "+"
    private var minutesToAdjust: Int = 0
    private var delaySeconds: Int = 3

    private val handler = Handler(Looper.getMainLooper())
    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            updateTime()
            handler.postDelayed(this, 1000) // Update every second
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupFullscreen()
        setContentView(R.layout.activity_lockscreen)

        // Get extras
        operation = intent.getStringExtra("operation") ?: "+"
        minutesToAdjust = intent.getIntExtra("minutes", 0)
        delaySeconds = intent.getIntExtra("delay_seconds", 3)

        // Initialize views
        timeText = findViewById(R.id.timeText)
        dateText = findViewById(R.id.dateText)
        wallpaperImage = findViewById(R.id.wallpaperImage)

        // Load wallpaper
        loadWallpaper()

        // Start with black screen, then show after delay
        findViewById<View>(R.id.lockContainer).alpha = 0f

        Handler(Looper.getMainLooper()).postDelayed({
            findViewById<View>(R.id.lockContainer).animate()
                .alpha(1f)
                .setDuration(300)
                .start()
        }, (delaySeconds * 1000).toLong())
    }

    override fun onResume() {
        super.onResume()
        hideSystemUI()
        startTimeUpdates()
    }

    override fun onPause() {
        super.onPause()
        stopTimeUpdates()
    }

    private fun setupFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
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

    private fun loadWallpaper() {
        val prefs = getSharedPreferences("magic_lock", MODE_PRIVATE)
        val wallpaperPath = prefs.getString("wallpaper_path", null)

        if (wallpaperPath != null) {
            try {
                val file = File(wallpaperPath)
                if (file.exists()) {
                    val bitmap = BitmapFactory.decodeFile(wallpaperPath)
                    wallpaperImage.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                // Keep default black background
            }
        }
    }

    private fun startTimeUpdates() {
        handler.post(updateTimeRunnable)
    }

    private fun stopTimeUpdates() {
        handler.removeCallbacks(updateTimeRunnable)
    }

    private fun updateTime() {
        val calendar = Calendar.getInstance()

        // Apply the time adjustment
        val adjustment = if (operation == "+") -minutesToAdjust else minutesToAdjust
        calendar.add(Calendar.MINUTE, adjustment)

        // Format time (HH:mm)
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        timeText.text = timeFormat.format(calendar.time)

        // Format date (day of week, day of month)
        val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))
        dateText.text = dateFormat.format(calendar.time)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Go back to keypad
        finish()
        overridePendingTransition(0, 0)
    }
}
