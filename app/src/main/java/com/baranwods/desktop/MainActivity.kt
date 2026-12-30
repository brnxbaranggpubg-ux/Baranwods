package com.baranwods.desktop

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var desktopApps: GridLayout
    private lateinit var startPanel: LinearLayout
    private lateinit var searchField: EditText
    private lateinit var appResults: LinearLayout
    private var installedApps: List<ResolveInfo> = emptyList()

    private val blue = Color.rgb(76, 151, 255)
    private val panel = Color.rgb(25, 37, 57)
    private val textColor = Color.rgb(242, 246, 255)
    private val muted = Color.rgb(174, 190, 211)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 29, 47)
        window.navigationBarColor = Color.rgb(13, 22, 36)
        window.decorView.systemUiVisibility = 0
        installedApps = loadApps()
        buildDesktop()
    }

    override fun onResume() {
        super.onResume()
        if (::desktopApps.isInitialized) {
            installedApps = loadApps()
            renderDesktopApps()
            if (::startPanel.isInitialized && startPanel.visibility == View.VISIBLE) {
                renderAppResults(searchField.text.toString())
            }
        }
    }

    private fun loadApps(): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
    }

    private fun buildDesktop() {
        root = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(13, 31, 57), Color.rgb(26, 58, 91), Color.rgb(13, 25, 43))
            )
        }

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(8))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "BaranWods"
            textSize = 25f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(textColor)
        }
        val subtitle = TextView(this).apply {
            text = "  DESKTOP"
            textSize = 10f
            letterSpacing = 0.18f
            setTextColor(blue)
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(brand)
        header.addView(subtitle)
        page.addView(header)
        page.addView(label("Your apps", 13f, muted).apply {
            setPadding(0, dp(8), 0, dp(10))
        })

        val scroll = ScrollView(this).apply { isFillViewport = true }
        desktopApps = GridLayout(this).apply {
            columnCount = 4
            alignmentMode = GridLayout.ALIGN_BOUNDS
            useDefaultMargins = false
        }
        scroll.addView(desktopApps)
        page.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val taskbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = rounded(Color.argb(235, 16, 26, 42), 22)
            setPadding(dp(8), dp(7), dp(8), dp(7))
        }
        taskbar.addView(taskButton("⊞", "Start") { toggleStartPanel() }, weighted())
        taskbar.addView(taskButton("▣", "Files") { openSavedFolderOrPicker() }, weighted())
        taskbar.addView(taskButton("⌕", "Apps") {
            toggleStartPanel()
            searchField.setText("")
            searchField.requestFocus()
        }, weighted())
        taskbar.addView(taskButton("⚙", "Settings") { openSettings() }, weighted())
        page.addView(taskbar, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(62)
        ))

        root.addView(page, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        buildStartPanel()
        setContentView(root)
        renderDesktopApps()
    }

    private fun buildStartPanel() {
        startPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(24, 36, 55), 24)
            elevation = dp(18).toFloat()
            setPadding(dp(16), dp(16), dp(16), dp(12))
            visibility = View.GONE
        }

        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleRow.addView(label("Start", 21f, textColor, true), LinearLayout.LayoutParams(0, dp(42), 1f))
        titleRow.addView(label("✕", 18f, muted).apply {
            gravity = Gravity.CENTER
            setOnClickListener { startPanel.visibility = View.GONE }
        }, LinearLayout.LayoutParams(dp(42), dp(42)))
        startPanel.addView(titleRow)

        searchField = EditText(this).apply {
            hint = "Search apps"
            setSingleLine(true)
            textSize = 15f
            setTextColor(textColor)
            setHintTextColor(muted)
            background = rounded(Color.rgb(39, 54, 76), 14)
            setPadding(dp(14), 0, dp(14), 0)
            addTextChangedListener(SimpleTextWatcher { renderAppResults(it) })
        }
        startPanel.addView(searchField, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        ).apply { topMargin = dp(8); bottomMargin = dp(10) })

        val scroll = ScrollView(this)
        appResults = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(appResults)
        startPanel.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        startPanel.addView(label("Apps are opened using Android", 11f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        })

        val params = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(500), Gravity.BOTTOM
        ).apply {
            leftMargin = dp(10)
            rightMargin = dp(10)
            bottomMargin = dp(82)
        }
        root.addView(startPanel, params)
        renderAppResults("")
    }

    private fun renderDesktopApps() {
        desktopApps.removeAllViews()
        val shown = installedApps.take(20)
        shown.forEach { info ->
            desktopApps.addView(appTile(info), GridLayout.LayoutParams().apply {
                width = 0
                height = dp(104)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(2), dp(2), dp(2), dp(2))
            })
        }
        if (shown.isEmpty()) {
            desktopApps.addView(label("No launchable apps found.", 14f, muted))
        }
    }

    private fun appTile(info: ResolveInfo): View {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(8), dp(4), dp(8))
            background = rounded(Color.argb(28, 255, 255, 255), 16)
            setOnClickListener { launchApp(info) }
        }
        val icon = ImageView(this).apply {
            setImageDrawable(info.loadIcon(packageManager))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        tile.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
        tile.addView(TextView(this).apply {
            text = info.loadLabel(packageManager).toString()
            textSize = 11f
            setTextColor(textColor)
            gravity = Gravity.CENTER
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34)))
        return tile
    }

    private fun renderAppResults(query: String) {
        if (!::appResults.isInitialized) return
        appResults.removeAllViews()
        val matches = installedApps.filter {
            it.loadLabel(packageManager).toString().contains(query.trim(), ignoreCase = true)
        }.take(100)
        matches.forEach { info ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), dp(6), dp(8), dp(6))
                background = rounded(Color.argb(35, 255, 255, 255), 12)
                setOnClickListener {
                    startPanel.visibility = View.GONE
                    launchApp(info)
                }
            }
            row.addView(ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
            }, LinearLayout.LayoutParams(dp(34), dp(34)))
            row.addView(label(info.loadLabel(packageManager).toString(), 14f, textColor),
                LinearLayout.LayoutParams(0, dp(42), 1f).apply { leftMargin = dp(12) })
            appResults.addView(row, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50)
            ).apply { bottomMargin = dp(5) })
        }
        if (matches.isEmpty()) {
            appResults.addView(label("No apps match your search.", 13f, muted))
        }
    }

    private fun launchApp(info: ResolveInfo) {
        val launch = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
        if (launch != null) {
            try {
                startActivity(launch)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, "App could not be opened.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleStartPanel() {
        startPanel.visibility = if (startPanel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        if (startPanel.visibility == View.VISIBLE) {
            searchField.setText("")
        }
    }

    private fun openSavedFolderOrPicker() {
        val saved = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_TREE_URI, null)
        if (saved != null) {
            openFileBrowser(Uri.parse(saved))
        } else {
            openFolderPicker()
        }
    }

    private fun openFolderPicker() {
        try {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), REQUEST_FOLDER)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No file picker is available on this device.", Toast.LENGTH_LONG).show()
        }
    }

    private fun openFileBrowser(uri: Uri) {
        startActivity(Intent(this, FileBrowserActivity::class.java).apply {
            data = uri
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        })
    }

    private fun openSettings() {
        try {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Settings could not be opened.", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("The document picker result is handled for Android compatibility.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_FOLDER && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                try {
                    contentResolver.takePersistableUriPermission(uri, flags)
                } catch (_: SecurityException) {
                    // Some document providers issue temporary grants only.
                }
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString(KEY_TREE_URI, uri.toString())
                    .apply()
                Toast.makeText(this, "Folder access granted by Android.", Toast.LENGTH_LONG).show()
                openFileBrowser(uri)
            }
        }
    }

    private fun taskButton(symbol: String, caption: String, action: () -> Unit): View {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setOnClickListener { action() }
        }
        item.addView(label(symbol, 22f, textColor).apply { gravity = Gravity.CENTER })
        item.addView(label(caption, 10f, muted).apply { gravity = Gravity.CENTER })
        return item
    }

    private fun weighted() = LinearLayout.LayoutParams(0, dp(48), 1f)

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val REQUEST_FOLDER = 4102
        private const val PREFS = "baranwods_desktop"
        private const val KEY_TREE_URI = "selected_tree_uri"
    }
}
