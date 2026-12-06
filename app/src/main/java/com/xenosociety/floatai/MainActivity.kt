package com.xenosociety.floatai

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("floatai", MODE_PRIVATE)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val apiKey = EditText(this).apply { hint = "API key"; setText(prefs.getString("key","")) }
        val baseUrl = EditText(this).apply { hint = "Base URL"; setText(prefs.getString("url","https://api.openai.com/v1")) }
        val model = EditText(this).apply { hint = "Model"; setText(prefs.getString("model","gpt-4o-mini")) }

        val saveStart = Button(this).apply {
            text = "Simpan & Mulai Overlay"
            setOnClickListener {
                prefs.edit().putString("key", apiKey.text.toString())
                    .putString("url", baseUrl.text.toString())
                    .putString("model", model.text.toString()).apply()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                } else {
                    startForegroundService(Intent(this@MainActivity, OverlayService::class.java))
                    Toast.makeText(this@MainActivity, "Overlay aktif", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val accBtn = Button(this).apply {
            text = "Aktifkan Accessibility (Stealth Capture)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        listOf(apiKey, baseUrl, model, saveStart, accBtn).forEach { layout.addView(it) }
        setContentView(layout)
    }
}
