package com.digino.launcher

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var wallpaper: ImageView
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var apps: GridLayout
    private val prefs by lazy { getSharedPreferences("launcher_settings", MODE_PRIVATE) }
    private val handler = Handler(Looper.getMainLooper())
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        updateClock()
        loadApps()
        loadWallpaper()
        handler.post(ticker)
    }

    private val ticker = object : Runnable {
        override fun run() {
            updateClock()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    private fun buildScreen() {
        window.statusBarColor = Color.rgb(9, 20, 48)
        window.navigationBarColor = Color.rgb(9, 20, 48)
        root = FrameLayout(this)
        wallpaper = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        root.addView(wallpaper, FrameLayout.LayoutParams(-1, -1))
        val shade = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 34, 20, 12)
            setBackgroundColor(Color.argb(65, 0, 0, 0))
        }
        root.addView(shade, FrameLayout.LayoutParams(-1, -1))
        val bar = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        bar.addView(TextView(this).apply {
            text = "9:41  •  ●●●  ▰"
            textSize = 13f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        bar.addView(button("☷") { ControlCenter.show(this@MainActivity) })
        bar.addView(button("⚙") { settings() })
        shade.addView(bar)
        clock = TextView(this).apply {
            textSize = 58f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            setPadding(0, 25, 0, 0)
        }
        date = TextView(this).apply {
            textSize = 16f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
        }
        shade.addView(clock)
        shade.addView(date)
        val widgets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        widgets.addView(widget("تهران  ☀", "۲۳°  •  صاف"), LinearLayout.LayoutParams(0, 125, 1f).apply { setMargins(4, 20, 4, 12) })
        val battery = (getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        widgets.addView(widget("◉  $battery٪", "باتری"), LinearLayout.LayoutParams(0, 125, 1f).apply { setMargins(4, 20, 4, 12) })
        shade.addView(widgets)
        shade.addView(widget("♫  در حال پخش", "کنترل موسیقی"), LinearLayout.LayoutParams(-1, 68).apply { setMargins(4, 4, 4, 12) })
        val search = EditText(this).apply {
            hint = "جست‌وجوی برنامه‌ها"
            textSize = 14f
            setSingleLine()
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            background = rounded(Color.argb(100, 255, 255, 255), 35)
            setPadding(18, 8, 18, 8)
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { query = s?.toString().orEmpty(); loadApps() }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        shade.addView(search, LinearLayout.LayoutParams(-1, 48).apply { setMargins(0, 8, 0, 8) })
        val scroll = ScrollView(this)
        apps = GridLayout(this).apply { columnCount = 4 }
        scroll.addView(apps, ViewGroup.LayoutParams(-1, -2))
        shade.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val dock = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            background = rounded(Color.argb(150, 230, 235, 250), 45)
            setPadding(8, 8, 8, 8)
        }
        listOf("☎", "🌐", "✉", "♫").forEach { symbol ->
            dock.addView(TextView(this).apply {
                text = symbol; textSize = 27f; gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
            }, LinearLayout.LayoutParams(0, 58, 1f))
        }
        shade.addView(dock, LinearLayout.LayoutParams(-1, 70).apply { setMargins(0, 8, 0, 4) })
        root.addView(DynamicIsland.create(this))
        setContentView(root)
    }

    private fun button(label: String, action: () -> Unit) = TextView(this).apply {
        text = label; textSize = 24f; setTextColor(Color.WHITE); setPadding(12, 4, 12, 4)
        setOnClickListener { action() }
    }

    private fun widget(title: String, subtitle: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
        background = rounded(Color.argb(155, 25, 40, 75), 28)
        addView(TextView(this@MainActivity).apply { text = title; textSize = 19f; setTextColor(Color.WHITE); gravity = Gravity.CENTER })
        addView(TextView(this@MainActivity).apply { text = subtitle; textSize = 13f; setTextColor(Color.WHITE); gravity = Gravity.CENTER })
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius.toFloat()
        setStroke(1, Color.argb(70, 255, 255, 255))
    }

    private fun updateClock() {
        clock.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val c = Calendar.getInstance()
        date.text = SimpleDateFormat("EEEE, d MMMM", Locale("fa")).format(c.time)
    }

    private fun loadApps() {
        if (!::apps.isInitialized) return
        apps.removeAllViews()
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .filter { it.loadLabel(packageManager).toString().contains(query, true) }
            .sortedBy { it.loadLabel(packageManager).toString() }
            .forEach { info ->
                val item = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(3, 8, 3, 8) }
                item.addView(ImageView(this).apply {
                    setImageDrawable(info.loadIcon(packageManager))
                    layoutParams = LinearLayout.LayoutParams(52, 52)
                })
                item.addView(TextView(this).apply {
                    text = info.loadLabel(packageManager); textSize = 10f; gravity = Gravity.CENTER
                    setTextColor(Color.WHITE); maxLines = 1
                })
                item.setOnClickListener {
                    packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let { startActivity(it) }
                }
                apps.addView(item, GridLayout.LayoutParams().apply {
                    width = 0; height = -2; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                })
            }
    }

    private fun settings() {
        val options = arrayOf("تغییر تصویر پس‌زمینه", "دسترسی اعلان‌ها", "تنظیمات سیستم")
        AlertDialog.Builder(this).setTitle("شخصی‌سازی").setItems(options) { _, i ->
            when (i) {
                0 -> startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE), 100)
                1 -> startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                2 -> startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }.show()
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            prefs.edit().putString("wallpaper", uri.toString()).apply()
            loadWallpaper()
        }
    }

    private fun loadWallpaper() {
        prefs.getString("wallpaper", null)?.let { try { wallpaper.setImageURI(Uri.parse(it)) } catch (_: Exception) {} }
    }
}
