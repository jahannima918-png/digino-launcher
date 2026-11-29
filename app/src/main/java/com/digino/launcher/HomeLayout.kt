package com.digino.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

object HomeLayout {

    private const val PREFS = "launcher_layout"
    private const val KEY_ORDER = "app_order"
    private const val KEY_PAGES = "app_pages"

    private var currentPage = 0

    fun create(
        activity: Activity,
        packages: List<String>,
        onOpen: (String) -> Unit
    ): LinearLayout {

        val prefs = activity.getSharedPreferences(
            PREFS,
            Activity.MODE_PRIVATE
        )

        val savedOrder = prefs.getString(KEY_ORDER, "") ?: ""

        val ordered = savedOrder
            .split("|")
            .filter { it.isNotBlank() && packages.contains(it) }
            .toMutableList()

        packages.forEach {
            if (!ordered.contains(it)) ordered.add(it)
        }

        prefs.edit()
            .putString(KEY_ORDER, ordered.joinToString("|"))
            .apply()

        val savedPages = prefs.getString(KEY_PAGES, "") ?: ""
        val pageMap = mutableMapOf<String, Int>()

        savedPages.split("|").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                parts[0].toIntOrNull()?.let { pageMap[parts[1]] = it }
            }
        }

        ordered.forEach {
            if (!pageMap.containsKey(it)) pageMap[it] = 0
        }

        fun save() {
            prefs.edit()
                .putString(KEY_ORDER, ordered.joinToString("|"))
                .putString(
                    KEY_PAGES,
                    pageMap.entries.joinToString("|") {
                        "${it.value}:${it.key}"
                    }
                )
                .apply()
        }

        val result = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }

        val pageContainer = FrameLayout(activity)

        val pageView = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
        }

        pageContainer.addView(
            pageView,
            FrameLayout.LayoutParams(-1, -1)
        )

        result.addView(
            pageContainer,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val pageButtons = LinearLayout(activity).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 12, 0, 12)
        }

        result.addView(pageButtons)

        val pages = (pageMap.values.maxOrNull() ?: 0) + 1

        fun render() {

            pageView.removeAllViews()
            pageButtons.removeAllViews()

            val pageCount = maxOf(
                1,
                (pageMap.values.maxOrNull() ?: 0) + 1
            )

            if (currentPage >= pageCount) {
                currentPage = pageCount - 1
            }

            val pageApps = ordered.filter {
                pageMap[it] == currentPage
            }

            var row: LinearLayout? = null

            pageApps.forEachIndexed { index, packageName ->

                if (index % 4 == 0) {
                    row = LinearLayout(activity).apply {
                        gravity = Gravity.CENTER
                        orientation = LinearLayout.HORIZONTAL
                    }

                    pageView.addView(
                        row,
                        LinearLayout.LayoutParams(-1, -2)
                    )
                }

                val appInfo = try {
                    activity.packageManager.getApplicationInfo(
                        packageName,
                        0
                    )
                } catch (_: Exception) {
                    null
                } ?: return@forEachIndexed

                val appName = activity.packageManager
                    .getApplicationLabel(appInfo).toString()

                val icon = ImageView(activity).apply {
                    setImageDrawable(
                        activity.packageManager
                            .getApplicationIcon(appInfo)
                    )
                    layoutParams = LinearLayout.LayoutParams(
                        52,
                        52
                    )
                }

                val name = TextView(activity).apply {
                    text = appName
                    textSize = 11f
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    maxLines = 1
                }

                val item = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(5, 12, 5, 12)
                    addView(icon)
                    addView(name)
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        -2,
                        1f
                    ).apply {
                        setMargins(3, 5, 3, 5)
                    }
                }

                item.setOnClickListener {
                    onOpen(packageName)
                }

                item.setOnLongClickListener {

                    val options = arrayOf(
                        "انتقال به صفحه قبل",
                        "انتقال به صفحه بعد",
                        "انتقال به صفحه جدید",
                        "باز کردن برنامه"
                    )

                    AlertDialog.Builder(activity)
                        .setTitle(appName)
                        .setItems(options) { _, choice ->

                            when (choice) {

                                0 -> {
                                    if (currentPage > 0) {
                                        pageMap[packageName] =
                                            currentPage - 1
                                        save()
                                        render()
                                    }
                                }

                                1 -> {
                                    pageMap[packageName] =
                                        currentPage + 1
                                    save()
                                    render()
                                }

                                2 -> {
                                    pageMap[packageName] =
                                        (pageMap.values.maxOrNull() ?: 0) + 1
                                    save()
                                    currentPage = pageMap[packageName] ?: 0
                                    render()
                                }

                                3 -> onOpen(packageName)
                            }
                        }
                        .show()

                    true
                }

                row?.addView(item)
            }

            for (page in 0 until pageCount) {

                val button = TextView(activity).apply {
                    text = if (page == currentPage) "●" else "○"
                    textSize = 19f
                    setTextColor(Color.WHITE)
                    setPadding(10, 5, 10, 5)

                    setOnClickListener {
                        currentPage = page
                        render()
                    }
                }

                pageButtons.addView(button)
            }
        }

        var downX = 0f

        pageContainer.setOnTouchListener { _, event ->

            when (event.action) {

                android.view.MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                    true
                }

                android.view.MotionEvent.ACTION_UP -> {

                    val difference = event.x - downX

                    if (difference < -80) {
                        currentPage++
                    } else if (difference > 80) {
                        currentPage = maxOf(0, currentPage - 1)
                    }

                    currentPage = currentPage.coerceAtMost(
                        (pageMap.values.maxOrNull() ?: 0)
                    )

                    render()
                    true
                }

                else -> true
            }
        }

        save()
        render()

        return result
    }
}
