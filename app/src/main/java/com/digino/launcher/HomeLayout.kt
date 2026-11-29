package com.digino.launcher

import android.app.Activitypackage com.digino.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.DragEvent
import android.widget.*

object HomeLayout {

    private const val PREFS = "launcher_layout"
    private const val KEY_ORDER = "app_order"
    private const val KEY_PAGES = "app_pages"
    private const val KEY_HIDDEN = "hidden_apps"
    private const val KEY_FOLDERS = "app_folders"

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

        val hidden = prefs.getStringSet(
            KEY_HIDDEN,
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        val ordered = prefs.getString(KEY_ORDER, "")
            ?.split("|")
            ?.filter { it.isNotBlank() && packages.contains(it) }
            ?.toMutableList() ?: mutableListOf()

        packages.forEach {
            if (!ordered.contains(it)) ordered.add(it)
        }

        val pageMap = mutableMapOf<String, Int>()

        prefs.getString(KEY_PAGES, "")?.split("|")
            ?.forEach {
                val parts = it.split(":")
                if (parts.size == 2) {
                    pageMap[parts[1]] = parts[0].toIntOrNull() ?: 0
                }
            }

        ordered.forEach {
            if (!pageMap.containsKey(it)) pageMap[it] = 0
        }

        val folders = mutableMapOf<String, MutableList<String>>()

        prefs.getString(KEY_FOLDERS, "")?.split("|")
            ?.forEach { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) {
                    folders[parts[0]] =
                        parts[1].split(",").filter { it.isNotBlank() }
                            .toMutableList()
                }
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
                .putStringSet(KEY_HIDDEN, hidden)
                .putString(
                    KEY_FOLDERS,
                    folders.entries.joinToString("|") {
                        "${it.key}=${it.value.joinToString(",")}"
                    }
                )
                .apply()
        }

        val result = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }

        val pageView = GridLayout(activity).apply {
            columnCount = 4
            rowCount = 20
            useDefaultMargins = false
        }

        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            addView(pageView)
        }

        result.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val pageButtons = LinearLayout(activity).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 8, 0, 8)
        }

        result.addView(pageButtons)

        fun appName(pkg: String): String {
            return try {
                activity.packageManager.getApplicationLabel(
                    activity.packageManager.getApplicationInfo(pkg, 0)
                ).toString()
            } catch (_: Exception) {
                pkg
            }
        }

        fun openFolder(folderId: String) {
            val apps = folders[folderId] ?: return

            val names = apps.map { appName(it) }.toTypedArray()

            AlertDialog.Builder(activity)
                .setTitle("پوشه برنامه‌ها")
                .setItems(names) { _, index ->
                    onOpen(apps[index])
                }
                .setNegativeButton("بستن", null)
                .show()
        }

        fun render() {

            pageView.removeAllViews()
            pageButtons.removeAllViews()

            val visibleApps = ordered.filter {
                !hidden.contains(it) &&
                    folders.values.none { list -> list.contains(it) }
            }

            val pageCount = maxOf(
                1,
                (pageMap.values.maxOrNull() ?: 0) + 1
            )

            if (currentPage >= pageCount) {
                currentPage = pageCount - 1
            }

            val currentItems = visibleApps.filter {
                pageMap[it] == currentPage
            }

            fun addItem(
                label: String,
                icon: android.graphics.drawable.Drawable?,
                identifier: String,
                isFolder: Boolean = false
            ) {

                val item = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(5, 12, 5, 12)
                    tag = identifier
                }

                val image = ImageView(activity).apply {
                    setImageDrawable(icon)
                    layoutParams = LinearLayout.LayoutParams(55, 55)
                }

                val name = TextView(activity).apply {
                    text = label
                    textSize = 11f
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    maxLines = 1
                    typeface = Typeface.DEFAULT_BOLD
                }

                item.addView(image)
                item.addView(name)

                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = -2
                    columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED,
                        1f
                    )
                    setMargins(3, 5, 3, 5)
                }

                pageView.addView(item, params)

                item.setOnClickListener {
                    if (isFolder) {
                        openFolder(identifier)
                    } else {
                        onOpen(identifier)
                    }
                }

                item.setOnLongClickListener {

                    if (!isFolder) {
                        val clip = ClipData.newPlainText(
                            "app",
                            identifier
                        )

                        val shadow = View.DragShadowBuilder(item)

                        item.startDragAndDrop(
                            clip,
                            shadow,
                            identifier,
                            0
                        )
                    }

                    true
                }

                item.setOnDragListener { target, event ->

                    when (event.action) {

                        DragEvent.ACTION_DRAG_STARTED -> true

                        DragEvent.ACTION_DRAG_ENTERED -> {
                            target.alpha = 0.5f
                            true
                        }

                        DragEvent.ACTION_DRAG_EXITED -> {
                            target.alpha = 1f
                            true
                        }

                        DragEvent.ACTION_DROP -> {

                            target.alpha = 1f

                            val source = event.localState as? String
                                ?: return@setOnDragListener false

                            if (source == identifier) {
                                return@setOnDragListener true
                            }

                            if (!isFolder &&
                                source != identifier &&
                                ordered.contains(source) &&
                                ordered.contains(identifier)
                            ) {

                                val sourcePage = pageMap[source] ?: 0
                                val targetPage = pageMap[identifier] ?: 0

                                if (sourcePage == targetPage) {

                                    val folderId =
                                        "folder_${System.currentTimeMillis()}"

                                    folders[folderId] = mutableListOf(
                                        identifier,
                                        source
                                    )

                                    ordered.remove(source)
                                    ordered.remove(identifier)

                                    ordered.add(0, folderId)

                                    pageMap.remove(source)
                                    pageMap.remove(identifier)
                                    pageMap[folderId] = currentPage

                                    save()
                                    render()
                                }
                            } else if (isFolder) {

                                val list = folders[identifier]

                                if (list != null &&
                                    !list.contains(source)
                                ) {
                                    list.add(source)
                                    ordered.remove(source)
                                    pageMap.remove(source)
                                    save()
                                    render()
                                }
                            }

                            true
                        }

                        DragEvent.ACTION_DRAG_ENDED -> {
                            target.alpha = 1f
                            true
                        }

                        else -> true
                    }
                }

                if (!isFolder) {
                    item.setOnTouchListener { view, event ->
                        if (event.action == android.view.MotionEvent.ACTION_UP) {
                            view.performClick()
                        }
                        false
                    }
                }
            }

            currentItems.forEach { pkg ->

                val info = try {
                    activity.packageManager.getApplicationInfo(pkg, 0)
                } catch (_: Exception) {
                    null
                } ?: return@forEach

                val icon = activity.packageManager.getApplicationIcon(info)

                addItem(
                    appName(pkg),
                    icon,
                    pkg
                )
            }

            folders.forEach { (folderId, apps) ->

                if (pageMap[folderId] == currentPage) {

                    val folderIcon = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 18f
                        setColor(Color.rgb(65, 75, 100))
                    }

                    val folderView = TextView(activity).apply {
                        text = "📁"
                        textSize = 34f
                        gravity = Gravity.CENTER
                        background = folderIcon
                    }

                    val item = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        setPadding(5, 12, 5, 12)
                        addView(
                            folderView,
                            LinearLayout.LayoutParams(55, 55)
                        )
                        addView(TextView(activity).apply {
                            text = "پوشه (${apps.size})"
                            textSize = 11f
                            gravity = Gravity.CENTER
                            setTextColor(Color.WHITE)
                        })
                    }

                    item.setOnClickListener {
                        openFolder(folderId)
                    }

                    item.setOnLongClickListener {
                        AlertDialog.Builder(activity)
                            .setTitle("مدیریت پوشه")
                            .setItems(
                                arrayOf("باز کردن", "حذف پوشه")
                            ) { _, choice ->
                                if (choice == 0) {
                                    openFolder(folderId)
                                } else {
                                    val members = folders.remove(folderId)
                                        ?: mutableListOf()

                                    members.forEach {
                                        ordered.add(it)
                                        pageMap[it] = currentPage
                                    }

                                    ordered.remove(folderId)
                                    pageMap.remove(folderId)

                                    save()
                                    render()
                                }
                            }
                            .show()
                        true
                    }

                    pageView.addView(
                        item,
                        GridLayout.LayoutParams().apply {
                            width = 0
                            height = -2
                            columnSpec = GridLayout.spec(
                                GridLayout.UNDEFINED,
                                1f
                            )
                            setMargins(3, 5, 3, 5)
                        }
                    )
                }
            }

            for (page in 0 until pageCount) {

                val button = TextView(activity).apply {
                    text = if (page == currentPage) "●" else "○"
                    textSize = 20f
                    setTextColor(Color.WHITE)
                    setPadding(12, 5, 12, 5)

                    setOnClickListener {
                        currentPage = page
                        render()
                    }
                }

                pageButtons.addView(button)
            }
        }

        save()
        render()

        return result
    }
}
import android.app.AlertDialog
import android.content.ClipData
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.DragEvent
import android.widget.*

object HomeLayout {

    private const val PREFS = "launcher_layout"
    private const val KEY_ORDER = "app_order"
    private const val KEY_PAGES = "app_pages"
    private const val KEY_HIDDEN = "hidden_apps"
    private const val KEY_FOLDERS = "app_folders"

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

        val hidden = prefs.getStringSet(
            KEY_HIDDEN,
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        val ordered = prefs.getString(KEY_ORDER, "")
            ?.split("|")
            ?.filter { it.isNotBlank() && packages.contains(it) }
            ?.toMutableList() ?: mutableListOf()

        packages.forEach {
            if (!ordered.contains(it)) ordered.add(it)
        }

        val pageMap = mutableMapOf<String, Int>()

        prefs.getString(KEY_PAGES, "")?.split("|")
            ?.forEach {
                val parts = it.split(":")
                if (parts.size == 2) {
                    pageMap[parts[1]] = parts[0].toIntOrNull() ?: 0
                }
            }

        ordered.forEach {
            if (!pageMap.containsKey(it)) pageMap[it] = 0
        }

        val folders = mutableMapOf<String, MutableList<String>>()

        prefs.getString(KEY_FOLDERS, "")?.split("|")
            ?.forEach { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) {
                    folders[parts[0]] =
                        parts[1].split(",").filter { it.isNotBlank() }
                            .toMutableList()
                }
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
                .putStringSet(KEY_HIDDEN, hidden)
                .putString(
                    KEY_FOLDERS,
                    folders.entries.joinToString("|") {
                        "${it.key}=${it.value.joinToString(",")}"
                    }
                )
                .apply()
        }

        val result = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }

        val pageView = GridLayout(activity).apply {
            columnCount = 4
            rowCount = 20
            useDefaultMargins = false
        }

        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            addView(pageView)
        }

        result.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val pageButtons = LinearLayout(activity).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 8, 0, 8)
        }

        result.addView(pageButtons)

        fun appName(pkg: String): String {
            return try {
                activity.packageManager.getApplicationLabel(
                    activity.packageManager.getApplicationInfo(pkg, 0)
                ).toString()
            } catch (_: Exception) {
                pkg
            }
        }

        fun openFolder(folderId: String) {
            val apps = folders[folderId] ?: return

            val names = apps.map { appName(it) }.toTypedArray()

            AlertDialog.Builder(activity)
                .setTitle("پوشه برنامه‌ها")
                .setItems(names) { _, index ->
                    onOpen(apps[index])
                }
                .setNegativeButton("بستن", null)
                .show()
        }

        fun render() {

            pageView.removeAllViews()
            pageButtons.removeAllViews()

            val visibleApps = ordered.filter {
                !hidden.contains(it) &&
                    folders.values.none { list -> list.contains(it) }
            }

            val pageCount = maxOf(
                1,
                (pageMap.values.maxOrNull() ?: 0) + 1
            )

            if (currentPage >= pageCount) {
                currentPage = pageCount - 1
            }

            val currentItems = visibleApps.filter {
                pageMap[it] == currentPage
            }

            fun addItem(
                label: String,
                icon: android.graphics.drawable.Drawable?,
                identifier: String,
                isFolder: Boolean = false
            ) {

                val item = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(5, 12, 5, 12)
                    tag = identifier
                }

                val image = ImageView(activity).apply {
                    setImageDrawable(icon)
                    layoutParams = LinearLayout.LayoutParams(55, 55)
                }

                val name = TextView(activity).apply {
                    text = label
                    textSize = 11f
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    maxLines = 1
                    typeface = Typeface.DEFAULT_BOLD
                }

                item.addView(image)
                item.addView(name)

                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = -2
                    columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED,
                        1f
                    )
                    setMargins(3, 5, 3, 5)
                }

                pageView.addView(item, params)

                item.setOnClickListener {
                    if (isFolder) {
                        openFolder(identifier)
                    } else {
                        onOpen(identifier)
                    }
                }

                item.setOnLongClickListener {

                    if (!isFolder) {
                        val clip = ClipData.newPlainText(
                            "app",
                            identifier
                        )

                        val shadow = View.DragShadowBuilder(item)

                        item.startDragAndDrop(
                            clip,
                            shadow,
                            identifier,
                            0
                        )
                    }

                    true
                }

                item.setOnDragListener { target, event ->

                    when (event.action) {

                        DragEvent.ACTION_DRAG_STARTED -> true

                        DragEvent.ACTION_DRAG_ENTERED -> {
                            target.alpha = 0.5f
                            true
                        }

                        DragEvent.ACTION_DRAG_EXITED -> {
                            target.alpha = 1f
                            true
                        }

                        DragEvent.ACTION_DROP -> {

                            target.alpha = 1f

                            val source = event.localState as? String
                                ?: return@setOnDragListener false

                            if (source == identifier) {
                                return@setOnDragListener true
                            }

                            if (!isFolder &&
                                source != identifier &&
                                ordered.contains(source) &&
                                ordered.contains(identifier)
                            ) {

                                val sourcePage = pageMap[source] ?: 0
                                val targetPage = pageMap[identifier] ?: 0

                                if (sourcePage == targetPage) {

                                    val folderId =
                                        "folder_${System.currentTimeMillis()}"

                                    folders[folderId] = mutableListOf(
                                        identifier,
                                        source
                                    )

                                    ordered.remove(source)
                                    ordered.remove(identifier)

                                    ordered.add(0, folderId)

                                    pageMap.remove(source)
                                    pageMap.remove(identifier)
                                    pageMap[folderId] = currentPage

                                    save()
                                    render()
                                }
                            } else if (isFolder) {

                                val list = folders[identifier]

                                if (list != null &&
                                    !list.contains(source)
                                ) {
                                    list.add(source)
                                    ordered.remove(source)
                                    pageMap.remove(source)
                                    save()
                                    render()
                                }
                            }

                            true
                        }

                        DragEvent.ACTION_DRAG_ENDED -> {
                            target.alpha = 1f
                            true
                        }

                        else -> true
                    }
                }

                if (!isFolder) {
                    item.setOnTouchListener { view, event ->
                        if (event.action == android.view.MotionEvent.ACTION_UP) {
                            view.performClick()
                        }
                        false
                    }
                }

                item.setOnDragListener(item.getTag() as? View.OnDragListener)
            }

            currentItems.forEach { pkg ->

                val info = try {
                    activity.packageManager.getApplicationInfo(pkg, 0)
                } catch (_: Exception) {
                    null
                } ?: return@forEach

                val icon = activity.packageManager.getApplicationIcon(info)

                addItem(
                    appName(pkg),
                    icon,
                    pkg
                )
            }

            folders.forEach { (folderId, apps) ->

                if (pageMap[folderId] == currentPage) {

                    val folderIcon = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 18f
                        setColor(Color.rgb(65, 75, 100))
                    }

                    val folderView = TextView(activity).apply {
                        text = "📁"
                        textSize = 34f
                        gravity = Gravity.CENTER
                        background = folderIcon
                    }

                    val item = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        setPadding(5, 12, 5, 12)
                        addView(
                            folderView,
                            LinearLayout.LayoutParams(55, 55)
                        )
                        addView(TextView(activity).apply {
                            text = "پوشه (${apps.size})"
                            textSize = 11f
                            gravity = Gravity.CENTER
                            setTextColor(Color.WHITE)
                        })
                    }

                    item.setOnClickListener {
                        openFolder(folderId)
                    }

                    item.setOnLongClickListener {
                        AlertDialog.Builder(activity)
                            .setTitle("مدیریت پوشه")
                            .setItems(
                                arrayOf("باز کردن", "حذف پوشه")
                            ) { _, choice ->
                                if (choice == 0) {
                                    openFolder(folderId)
                                } else {
                                    val members = folders.remove(folderId)
                                        ?: mutableListOf()

                                    members.forEach {
                                        ordered.add(it)
                                        pageMap[it] = currentPage
                                    }

                                    ordered.remove(folderId)
                                    pageMap.remove(folderId)

                                    save()
                                    render()
                                }
                            }
                            .show()
                        true
                    }

                    pageView.addView(
                        item,
                        GridLayout.LayoutParams().apply {
                            width = 0
                            height = -2
                            columnSpec = GridLayout.spec(
                                GridLayout.UNDEFINED,
                                1f
                            )
                            setMargins(3, 5, 3, 5)
                        }
                    )
                }
            }

            for (page in 0 until pageCount) {

                val button = TextView(activity).apply {
                    text = if (page == currentPage) "●" else "○"
                    textSize = 20f
                    setTextColor(Color.WHITE)
                    setPadding(12, 5, 12, 5)

                    setOnClickListener {
                        currentPage = page
                        render()
                    }
                }

                pageButtons.addView(button)
            }
        }

        save()
        render()

        return result
    }
}
