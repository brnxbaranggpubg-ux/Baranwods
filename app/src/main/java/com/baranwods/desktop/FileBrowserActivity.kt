package com.baranwods.desktop

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.documentfile.provider.DocumentFile
import java.util.ArrayDeque

class FileBrowserActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var title: TextView
    private val parents = ArrayDeque<DocumentFile>()
    private var current: DocumentFile? = null

    private val foregroundColor = Color.rgb(241, 246, 255)
    private val secondaryColor = Color.rgb(170, 188, 210)
    private val accentColor = Color.rgb(94, 160, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 29, 47)
        window.navigationBarColor = Color.rgb(13, 22, 36)

        val treeUri: Uri? = intent.data
        val root = treeUri?.let { DocumentFile.fromTreeUri(this, it) }
        if (root == null || !root.canRead()) {
            Toast.makeText(this, "Folder access is unavailable. Select the folder again.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(12))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(13, 31, 57), Color.rgb(20, 42, 66))
            )
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = TextView(this).apply {
            text = "‹"
            textSize = 34f
            setTextColor(foregroundColor)
            gravity = Gravity.CENTER
            setOnClickListener { navigateUp() }
        }
        header.addView(back, LinearLayout.LayoutParams(dp(42), dp(48)))
        title = TextView(this).apply {
            text = root.name ?: "Files"
            textSize = 21f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(foregroundColor)
            maxLines = 1
        }
        header.addView(title, LinearLayout.LayoutParams(0, dp(48), 1f))
        page.addView(header)
        page.addView(TextView(this).apply {
            text = "Selected folder"
            textSize = 12f
            setTextColor(accentColor)
            setPadding(dp(4), 0, 0, dp(12))
        })

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        page.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        page.addView(TextView(this).apply {
            text = "Only files in the folder you selected are shown."
            textSize = 11f
            setTextColor(secondaryColor)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(4))
        })
        setContentView(page)
        showFolder(root)
    }

    private fun showFolder(folder: DocumentFile) {
        current = folder
        title.text = folder.name ?: "Files"
        content.removeAllViews()
        val files = try {
            folder.listFiles().sortedWith(
                compareBy<DocumentFile> { !it.isDirectory }
                    .thenBy { (it.name ?: "").lowercase() }
            )
        } catch (_: SecurityException) {
            emptyList()
        }

        if (files.isEmpty()) {
            content.addView(TextView(this).apply {
                text = "This folder is empty or cannot be read."
                textSize = 14f
                setTextColor(secondaryColor)
                setPadding(dp(8), dp(20), dp(8), dp(20))
            })
            return
        }

        files.forEach { file ->
            val isDirectory = file.isDirectory
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(6), dp(12), dp(6))
                background = rounded(Color.argb(35, 255, 255, 255), 13)
                setOnClickListener {
                    if (isDirectory) {
                        parents.addLast(folder)
                        showFolder(file)
                    } else {
                        openFile(file)
                    }
                }
            }
            row.addView(TextView(this).apply {
                text = if (isDirectory) "▰" else "▤"
                textSize = 22f
                setTextColor(if (isDirectory) accentColor else secondaryColor)
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(dp(38), dp(44)))
            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
            }
            details.addView(TextView(this).apply {
                text = file.name ?: "Unnamed item"
                textSize = 14f
                setTextColor(foregroundColor)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            })
            details.addView(TextView(this).apply {
                text = if (isDirectory) "Folder" else file.type ?: "File"
                textSize = 10f
                setTextColor(secondaryColor)
                maxLines = 1
            })
            row.addView(details, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                leftMargin = dp(8)
            })
            row.addView(TextView(this).apply {
                text = "›"
                textSize = 22f
                setTextColor(secondaryColor)
            })
            content.addView(row, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(58)
            ).apply { bottomMargin = dp(6) })
        }
    }

    private fun navigateUp() {
        if (parents.isNotEmpty()) {
            showFolder(parents.removeLast())
        } else {
            finish()
        }
    }

    private fun openFile(file: DocumentFile) {
        try {
            val view = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(file.uri, file.type ?: "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(view, "Open file"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No app can open this file type.", Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(this, "Android denied access to this file.", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Use the in-app back button to navigate folders.")
    override fun onBackPressed() {
        navigateUp()
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
