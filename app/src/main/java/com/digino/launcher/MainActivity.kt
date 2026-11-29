package com.digino.launcher

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.graphics.Typeface

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 10, 22)
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 35, 20, 20)
            setBackgroundColor(Color.rgb(5, 10, 22))
        }

        val clock = TextView(this).apply {
            text = "21:47"
            textSize = 48f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "خوش آمدید"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        root.addView(clock)
        root.addView(subtitle)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply {
            columnCount = 4
        }

        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        val apps = packageManager.queryIntentActivities(intent, 0)
            .sortedBy { it.loadLabel(packageManager).toString() }

        for (app in apps) {
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(5, 18, 5, 18)
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                layoutParams = LinearLayout.LayoutParams(65, 65)
            }

            val name = TextView(this).apply {
                text = app.loadLabel(packageManager)
                textSize = 11f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            }

            item.addView(icon)
            item.addView(name)

            item.setOnClickListener {
                val launch = packageManager
                    .getLaunchIntentForPackage(app.activityInfo.packageName)
                launch?.let { startActivity(it) }
            }

            grid.addView(item)
        }

        scroll.addView(grid)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }
}
