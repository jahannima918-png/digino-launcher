package com.digino.launcher
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.provider.Settings
object ControlCenter {
    fun show(activity: Activity) {
        val labels = arrayOf("Wi-Fi و اینترنت", "بلوتوث", "حالت پرواز", "نمایشگر", "صدا")
        val actions = arrayOf(Settings.Panel.ACTION_INTERNET_CONNECTIVITY, Settings.ACTION_BLUETOOTH_SETTINGS,
            Settings.ACTION_AIRPLANE_MODE_SETTINGS, Settings.ACTION_DISPLAY_SETTINGS, Settings.ACTION_SOUND_SETTINGS)
        AlertDialog.Builder(activity).setTitle("مرکز کنترل")
            .setItems(labels) { _, which ->
                try { activity.startActivity(Intent(actions[which])) }
                catch (_: Exception) { activity.startActivity(Intent(Settings.ACTION_SETTINGS)) }
            }.setNegativeButton("بستن", null).show()
    }
}
