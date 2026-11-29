package com.digino.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import android.text.TextWatcher
import android.text.Editable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.icu.util.PersianCalendar

class MainActivity : Activity() {

    private lateinit var root: FrameLayout
    private lateinit var content: LinearLayout
    private lateinit var wallpaper: ImageView

    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var appContainer: LinearLayout
    private lateinit var notificationCard: TextView

    private var searchQuery = ""

    private val prefs by lazy {
        getSharedPreferences("launcher_settings", MODE_PRIVATE)
    }

    private var currentTheme = "dark"

    private val themes = mapOf(
        "dark" to Pair(Color.rgb(10, 14, 25), Color.WHITE),
        "light" to Pair(Color.rgb(242, 244, 249), Color.rgb(25, 30, 45)),
        "blue" to Pair(Color.rgb(5, 25, 55), Color.WHITE),
        "purple" to Pair(Color.rgb(35, 15, 55), Color.WHITE),
        "green" to Pair(Color.rgb(8, 45, 35), Color.WHITE),
        "orange" to Pair(Color.rgb(65, 30, 8), Color.WHITE)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        currentTheme = prefs.getString("theme", "dark") ?: "dark"

        createInterface()
        loadWallpaper()
        updateClock()
        loadApps()
        refreshNotificationCard()

        val handler = android.os.Handler(mainLooper)

        val clockRunnable = object : Runnable {
            override fun run() {
                updateClock()
                refreshNotificationCard()
                handler.postDelayed(this, 2000)
            }
        }

        handler.post(clockRunnable)
    }

    override fun onResume() {
        super.onResume()

        if (::notificationCard.isInitialized) {
            refreshNotificationCard()
        }
    }

    private fun createInterface() {

        val theme = themes[currentTheme] ?: themes["dark"]!!

        window.statusBarColor = theme.first
        window.navigationBarColor = theme.first

        root = FrameLayout(this)

        wallpaper = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        root.addView(
            wallpaper,
            FrameLayout.LayoutParams(-1, -1)
        )

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 15)
            setBackgroundColor(Color.argb(105, 0, 0, 0))
        }

        root.addView(
            content,
            FrameLayout.LayoutParams(-1, -1)
        )

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "HOME"
            textSize = 17f
            setTextColor(theme.second)
            typeface = Typeface.DEFAULT_BOLD
        }

        val settings = TextView(this).apply {
            text = "⚙"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(theme.second)
            setPadding(15, 5, 5, 5)
            setOnClickListener {
                showSettings()
            }
        }

        top.addView(
            title,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val control = TextView(this).apply {
            text = "☷"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(theme.second)
            setPadding(12, 5, 12, 5)

            setOnClickListener {
                ControlCenter.show(this@MainActivity)
            }
        }

        top.addView(control)
        top.addView(settings)
        content.addView(top)

        clock = TextView(this).apply {
            textSize = 55f
            gravity = Gravity.CENTER
            setTextColor(theme.second)
            typeface = Typeface.create(
                "sans-serif-light",
                Typeface.NORMAL
            )
            setPadding(0, 35, 0, 0)
        }

        date = TextView(this).apply {
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(theme.second)
            setPadding(0, 5, 0, 20)
        }

        content.addView(clock)
        content.addView(date)

        content.addView(HomeWidgets.create(this))

        notificationCard = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(15, 14, 15, 14)
            background = roundedBackground(
                Color.rgb(25, 28, 38),
                35
            )

            setOnClickListener {
                openNotificationSettings()
            }
        }

        content.addView(
            notificationCard,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(0, 5, 0, 18)
            }
        )

        val section = TextView(this).apply {
            text = "برنامه‌های من"
            textSize = 18f
            setTextColor(theme.second)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 10, 0, 15)
        }

        content.addView(section)

        // کادر جست‌وجوی برنامه‌ها

        val searchBox = EditText(this).apply {
            hint = "جست‌وجوی برنامه‌ها 🔍"
            textSize = 14f
            setSingleLine(true)
            setPadding(18, 12, 18, 12)
            setTextColor(theme.second)
            setHintTextColor(Color.LTGRAY)
            background = roundedBackground(
                Color.argb(65, 255, 255, 255),
                25
            )

            addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    searchQuery = s?.toString() ?: ""
                    loadApps()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            })
        }

        content.addView(
            searchBox,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(0, 0, 0, 12)
            }
        )

        val scroll = ScrollView(this)

        appContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(appContainer)

        content.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val bottom = TextView(this).apply {
            text = "HOME  •  PERSONAL SPACE"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(theme.second)
            setPadding(0, 15, 0, 10)
        }

        content.addView(bottom)

        setContentView(root)
    }

    private fun updateClock() {

        val time = SimpleDateFormat(
            "HH:mm",
            Locale.getDefault()
        )

        clock.text = time.format(Date())

        val calendar = PersianCalendar()

        val formatter = android.icu.text.SimpleDateFormat(
            "EEEE، d MMMM yyyy",
            Locale("fa", "IR")
        )

        formatter.calendar = calendar

        date.text = formatter.format(Date())
    }

    private fun loadApps() {

        appContainer.removeAllViews()

        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        val apps = packageManager
            .queryIntentActivities(intent, 0)
            .filter {
                it.activityInfo.packageName != packageName
            }
            .distinctBy {
                it.activityInfo.packageName
            }
            .filter {
                it.loadLabel(packageManager)
                    .toString()
                    .contains(searchQuery, ignoreCase = true)
            }
            .sortedBy {
                it.loadLabel(packageManager).toString()
            }

        val theme = themes[currentTheme] ?: themes["dark"]!!

        var row: LinearLayout? = null

        for ((index, app) in apps.withIndex()) {

            if (index % 4 == 0) {

                row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                }

                appContainer.addView(
                    row,
                    LinearLayout.LayoutParams(-1, -2)
                )
            }

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(3, 12, 3, 12)
                background = roundedBackground(
                    Color.argb(45, 255, 255, 255),
                    22
                )
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                layoutParams = LinearLayout.LayoutParams(55, 55)
            }

            val name = TextView(this).apply {
                text = app.loadLabel(packageManager)
                textSize = 11f
                setTextColor(theme.second)
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(2, 7, 2, 0)
            }

            item.addView(icon)
            item.addView(name)

            item.setOnClickListener {

                val launchIntent =
                    packageManager.getLaunchIntentForPackage(
                        app.activityInfo.packageName
                    )

                launchIntent?.let {
                    startActivity(it)
                }
            }

            row?.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f).apply {
                    setMargins(4, 5, 4, 5)
                }
            )
        }
    }

    private fun refreshNotificationCard() {

        if (!::notificationCard.isInitialized) return

        val enabledListeners = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        )

        val serviceName = ComponentName(
            this,
            NotificationService::class.java
        ).flattenToString()

        val isEnabled = enabledListeners
            ?.contains(serviceName) == true

        if (!isEnabled) {
            notificationCard.text =
                "● اعلان‌ها غیرفعال هستند\nبرای فعال‌سازی لمس کنید"
            return
        }

        val title = prefs.getString(
            "last_notification_title",
            ""
        ) ?: ""

        val message = prefs.getString(
            "last_notification_message",
            ""
        ) ?: ""

        if (title.isBlank() && message.isBlank()) {
            notificationCard.text =
                "● مرکز اعلان‌ها\nمنتظر دریافت اعلان جدید..."
        } else {
            notificationCard.text =
                "● $title\n$message"
        }
    }

    private fun openNotificationSettings() {

        try {
            startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            )
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "باز کردن تنظیمات اعلان‌ها ممکن نیست",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showSettings() {

        val options = arrayOf(
            "🎨 انتخاب تم",
            "🖼 تغییر تصویر پس‌زمینه",
            "🔔 دسترسی اعلان‌ها",
            "🔄 بازنشانی تنظیمات"
        )

        AlertDialog.Builder(this)
            .setTitle("شخصی‌سازی")
            .setItems(options) { _, which ->

                when (which) {
                    0 -> showThemes()
                    1 -> chooseWallpaper()
                    2 -> openNotificationSettings()
                    3 -> {
                        prefs.edit().clear().apply()
                        recreate()
                    }
                }
            }
            .show()
    }

    private fun showThemes() {

        val names = arrayOf(
            "Dark - دارک",
            "Light - لایت",
            "Blue - آبی",
            "Purple - بنفش",
            "Green - سبز",
            "Orange - نارنجی"
        )

        val keys = arrayOf(
            "dark",
            "light",
            "blue",
            "purple",
            "green",
            "orange"
        )

        AlertDialog.Builder(this)
            .setTitle("انتخاب پوسته")
            .setItems(names) { _, which ->

                currentTheme = keys[which]

                prefs.edit()
                    .putString("theme", currentTheme)
                    .apply()

                recreate()
            }
            .show()
    }

    private fun chooseWallpaper() {

        val intent = Intent(
            Intent.ACTION_OPEN_DOCUMENT
        ).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }

        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {

            val uri = data?.data ?: return

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            prefs.edit()
                .putString("wallpaper", uri.toString())
                .apply()

            loadWallpaper()
        }
    }

    private fun loadWallpaper() {

        val saved = prefs.getString("wallpaper", null)

        if (saved != null) {
            try {
                wallpaper.setImageURI(Uri.parse(saved))
            } catch (_: Exception) {
            }
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }
}
