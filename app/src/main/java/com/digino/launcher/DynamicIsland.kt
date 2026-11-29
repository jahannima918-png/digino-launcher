package com.digino.launcher

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

object DynamicIsland {

    private var message: TextView? = null
    private var island: LinearLayout? = null

    fun create(activity: Activity): View {

        val container = FrameLayout(activity).apply {
            layoutParams = FrameLayout.LayoutParams(
                -1, 65,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            )
            setPadding(12, 5, 12, 5)
        }

        island = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(22, 10, 22, 10)

            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 45f
                setStroke(1, Color.rgb(55, 55, 55))
            }

            elevation = 12f
        }

        val icon = TextView(activity).apply {
            text = "●"
            textSize = 12f
            setTextColor(Color.GREEN)
        }

        message = TextView(activity).apply {
            text = "همه‌چیز آماده است"
            textSize = 12f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(10, 0, 10, 0)
        }

        island?.addView(icon)
        island?.addView(message)

        container.addView(
            island,
            FrameLayout.LayoutParams(
                -2, 48,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            )
        )

        return container
    }

    fun refresh(activity: Activity) {

        val prefs = activity.getSharedPreferences(
            "launcher_settings",
            Activity.MODE_PRIVATE
        )

        val title = prefs.getString(
            "last_notification_title", ""
        ) ?: ""

        val text = prefs.getString(
            "last_notification_message", ""
        ) ?: ""

        val displayText = when {
            title.isNotBlank() && text.isNotBlank() ->
                "$title\n$text"

            title.isNotBlank() -> title

            else -> "همه‌چیز آماده است"
        }

        message?.text = displayText
    }
}
