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
import android.os.Handler
import android.os.Looper

object DynamicIsland {

    fun create(activity: Activity): View {

        val container = FrameLayout(activity).apply {
            layoutParams = FrameLayout.LayoutParams(
                -1,
                65,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            )
            setPadding(12, 5, 12, 5)
        }

        val island = LinearLayout(activity).apply {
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
            gravity = Gravity.CENTER
        }

        val message = TextView(activity).apply {
            text = "همه‌چیز آماده است"
            textSize = 12f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(10, 0, 10, 0)
        }

        island.addView(icon)
        island.addView(message)

        container.addView(
            island,
            FrameLayout.LayoutParams(
                -2,
                48,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            )
        )

        val handler = Handler(Looper.getMainLooper())

        fun showMessage(text: String) {
            message.text = text
            island.animate()
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(150)
                .withEndAction {
                    island.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150)
                        .start()
                }
                .start()
        }

        island.setOnClickListener {
            showMessage("مرکز اعلان‌ها")
            handler.postDelayed({
                message.text = "همه‌چیز آماده است"
            }, 2500)
        }

        return container
    }
}
