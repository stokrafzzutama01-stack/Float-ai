package com.xenosociety.floatai

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.*

class StealthOverlay(private val ctx: Context, private val wm: WindowManager) {
    var bubble: View? = null
    var panel: View? = null

    fun mountBubble(onTap: () -> Unit): View {
        val v = View(ctx).apply {
            setBackgroundColor(0x22000000.toInt()); alpha = 0.35f
            setOnClickListener { onTap() }
        }
        val lp = baseParams(72, 72).apply { gravity = Gravity.TOP or Gravity.END; x = 8; y = 260 }
        v.setOnTouchListener(drag(lp) { wm.updateViewLayout(bubble, lp) })
        bubble = v; wm.addView(v, lp); return v
    }

    fun mountPanel(v: View) {
        val lp = baseParams(760, WindowManager.LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.CENTER }
        lp.flags = lp.flags or WindowManager.LayoutParams.FLAG_SECURE
        panel = v; wm.addView(v, lp)
    }

    fun hidePanelOnly() { panel?.let { runCatching { wm.removeView(it) } }; panel = null }
    fun hide() { hidePanelOnly(); bubble?.let { runCatching { wm.removeView(it) } }; bubble = null }

    private fun baseParams(w: Int, h: Int): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE
        return WindowManager.LayoutParams(w, h, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT)
    }

    private fun drag(lp: WindowManager.LayoutParams, move: () -> Unit) = object : View.OnTouchListener {
        var ix=0; var iy=0; var tx=0f; var ty=0f
        override fun onTouch(v: View, e: MotionEvent): Boolean {
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { ix=lp.x; iy=lp.y; tx=e.rawX; ty=e.rawY }
                MotionEvent.ACTION_MOVE -> { lp.x=ix+(e.rawX-tx).toInt(); lp.y=iy+(e.rawY-ty).toInt(); move() }
            }
            return false
        }
    }
}
