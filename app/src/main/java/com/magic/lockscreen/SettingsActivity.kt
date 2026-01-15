package com.magic.lockscreen

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream

class SettingsActivity : AppCompatActivity() {

    private lateinit var presetMinutesInput: EditText
    private lateinit var delaySecondsInput: EditText
    private lateinit var wallpaperPreview: ImageView
    private lateinit var wallpaperPlaceholder: TextView
    private lateinit var selectWallpaperBtn: Button
    private lateinit var saveBtn: Button

    private var selectedWallpaperUri: Uri? = null
    private var savedWallpaperPath: String? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedWallpaperUri = uri
                loadImagePreview(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        initViews()
        loadSavedPreferences()
        setupListeners()
    }

    private fun initViews() {
        presetMinutesInput = findViewById(R.id.presetMinutesInput)
        delaySecondsInput = findViewById(R.id.delaySecondsInput)
        wallpaperPreview = findViewById(R.id.wallpaperPreview)
        wallpaperPlaceholder = findViewById(R.id.wallpaperPlaceholder)
        selectWallpaperBtn = findViewById(R.id.selectWallpaperBtn)
        saveBtn = findViewById(R.id.saveBtn)
    }

    private fun loadSavedPreferences() {
        val prefs = getSharedPreferences("magic_lock", MODE_PRIVATE)

        // Load preset minutes
        val presetMinutes = prefs.getInt("preset_minutes", 0)
        presetMinutesInput.setText(presetMinutes.toString())

        // Load delay seconds
        val delaySeconds = prefs.getInt("delay_seconds", 3)
        delaySecondsInput.setText(delaySeconds.toString())

        // Load wallpaper
        savedWallpaperPath = prefs.getString("wallpaper_path", null)
        if (savedWallpaperPath != null) {
            try {
                val file = File(savedWallpaperPath!!)
                if (file.exists()) {
                    val bitmap = BitmapFactory.decodeFile(savedWallpaperPath)
                    wallpaperPreview.setImageBitmap(bitmap)
                    wallpaperPlaceholder.visibility = View.GONE
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun setupListeners() {
        selectWallpaperBtn.setOnClickListener {
            openImagePicker()
        }

        wallpaperPreview.setOnClickListener {
            openImagePicker()
        }

        saveBtn.setOnClickListener {
            savePreferences()
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImage.launch(intent)
    }

    private fun loadImagePreview(uri: Uri) {
        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val bitmap = BitmapFactory.decodeStream(inputStream)
                wallpaperPreview.setImageBitmap(bitmap)
                wallpaperPlaceholder.visibility = View.GONE
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error al cargar imagen", Toast.LENGTH_SHORT).show()
        }
    }

    private fun savePreferences() {
        val prefs = getSharedPreferences("magic_lock", MODE_PRIVATE)
        val editor = prefs.edit()

        // Save preset minutes
        val presetMinutes = presetMinutesInput.text.toString().toIntOrNull() ?: 0
        editor.putInt("preset_minutes", presetMinutes)

        // Save delay seconds
        val delaySeconds = delaySecondsInput.text.toString().toIntOrNull() ?: 3
        editor.putInt("delay_seconds", delaySeconds)

        // Save wallpaper if new one selected
        if (selectedWallpaperUri != null) {
            try {
                val wallpaperPath = saveWallpaperToInternal(selectedWallpaperUri!!)
                if (wallpaperPath != null) {
                    editor.putString("wallpaper_path", wallpaperPath)
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error al guardar fondo", Toast.LENGTH_SHORT).show()
            }
        }

        editor.apply()
        Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun saveWallpaperToInternal(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(filesDir, "wallpaper.jpg")
            val outputStream = FileOutputStream(file)

            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
