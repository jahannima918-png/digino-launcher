package com.digino.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*

object ControlCenter {

    fun show(activity: Activity) {

        val layout = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 25, 22, 20)
            background = GradientDrawable().apply {
                setColor(Color.rgb(20, 24, 38))
                cornerRadius = 35f
            }
        }

        val title = TextView(activity).apply {
            text = "مرکز کنترل"
            textSize = 23f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 20)
        }

        layout.addView(title)

        val batteryManager =
            activity.getSystemService(Activity.BATTERY_SERVICE) as BatteryManager

        val battery = batteryManager.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        )

        val batteryText = TextView(activity).apply {
            text = "🔋 شارژ باتری: $battery درصد"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 20)
        }

        layout.addView(batteryText)

        fun addButton(
            text: String,
            action: () -> Unit
        ) {
            val button = Button(activity).apply {
                this.text = text
                textSize = 14f
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    setColor(Color.rgb(42, 52, 75))
                    cornerRadius = 22f
                }

                setOnClickListener {
                    action()
                }
            }

            layout.addView(
                button,
                LinearLayout.LayoutParams(
                    -1,
                    58
                ).apply {
                    setMargins(0, 5, 0, 5)
                }
            )
        }

        addButton("📶 وای‌فای و اینترنت") {
            openSettings(
                activity,
                Settings.Panel.ACTION_INTERNET_CONNECTIVITY
            )
        }

        addButton("🔵 بلوتوث") {
            openSettings(
                activity,
                Settings.ACTION_BLUETOOTH_SETTINGS
            )
        }

        addButton("✈️ حالت پرواز") {
            openSettings(
                activity,
                Settings.ACTION_AIRPLANE_MODE_SETTINGS
            )
        }

        addButton("🔦 چراغ‌قوه") {
            openSettings(
                activity,
                Settings.ACTION_SETTINGS
            )
        }

        addButton("🌙 مزاحم نشوید") {
            openSettings(
                activity,
                Settings.ACTION_SOUND_SETTINGS
            )
        }

        addButton("🔋 تنظیمات باتری") {
            openSettings(
                activity,
                Settings.ACTION_BATTERY_SAVER_SETTINGS
            )
        }

        addButton("⚙️ تنظیمات نمایشگر") {
            openSettings(
                activity,
                Settings.ACTION_DISPLAY_SETTINGS
            )
        }

        val brightnessTitle = TextView(activity).apply {
            text = "☀️ روشنایی صفحه"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 18, 0, 5)
        }

        layout.addView(brightnessTitle)

        val brightness = SeekBar(activity).apply {
            max = 100
            progress = 100

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {

                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        if (fromUser) {
                            val params =
                                activity.window.attributes

                            params.screenBrightness =
                                progress / 100f

                            activity.window.attributes = params
                        }
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {}
                }
            )
        }

        layout.addView(brightness)

        val scroll = ScrollView(activity)
        scroll.addView(layout)

        AlertDialog.Builder(activity)
            .setView(scroll)
            .setNegativeButton("بستن", null)
            .show()
    }

    private fun openSettings(
        activity: Activity,
        action: String
    ) {
        try {
            activity.startActivity(Intent(action))
        } catch (_: Exception) {
            activity.startActivity(
                Intent(Settings.ACTION_SETTINGS)
            )
        }
    }
}
