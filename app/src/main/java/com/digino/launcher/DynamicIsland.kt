package com.digino.launcher
import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
object DynamicIsland {
    fun create(activity: Activity): View {
        val label = TextView(activity).apply {
            text = "●  همه‌چیز آماده است"; textSize = 12f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); setPadding(22, 10, 22, 10)
            background = GradientDrawable().apply { setColor(Color.BLACK); cornerRadius = 45f }
        }
        return FrameLayout(activity).apply {
            addView(label, FrameLayout.LayoutParams(-2, 46, Gravity.TOP or Gravity.CENTER_HORIZONTAL))
        }
    }
}
