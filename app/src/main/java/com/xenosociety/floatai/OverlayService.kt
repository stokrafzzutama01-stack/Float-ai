package com.xenosociety.floatai

import android.app.*
import android.content.Intent
import android.os.IBinder
import android.view.WindowManager
import android.widget.*

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var stealth: StealthOverlay
    private val engine by lazy { AnswerEngine(getSharedPreferences("floatai", MODE_PRIVATE)) }

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        stealth = StealthOverlay(this, wm)
        startForeground(1, notif())
        stealth.mountBubble { toggle() }
    }

    private fun toggle() {
        if (stealth.panel != null) { stealth.hidePanelOnly(); return }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xEE101010.toInt()); setPadding(20, 20, 20, 20)
        }
        val out = TextView(this).apply {
            setTextColor(0xFFFFFFFF.toInt()); textSize = 14f; setPadding(0, 12, 0, 0)
        }
        val cap = Button(this).apply {
            text = "Jawab"
            setOnClickListener {
                val screen = getSharedPreferences("floatai", MODE_PRIVATE)
                    .getString("lastScreen", "").orEmpty()
                if (screen.isBlank()) { out.text = "Layar kosong."; return@setOnClickListener }
                out.text = "…"
                engine.answer("LAYAR:\n$screen") { a -> runOnUiThread { out.text = a } }
            }
        }
        root.addView(cap); root.addView(out)
        stealth.mountPanel(root)
    }

    private fun notif(): Notification {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
            nm.createNotificationChannel(NotificationChannel("s","s",NotificationManager.IMPORTANCE_MIN))
        return androidx.core.app.NotificationCompat.Builder(this,"s")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(".").setPriority(androidx.core.app.NotificationCompat.PRIORITY_MIN)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
