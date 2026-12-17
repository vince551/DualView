package com.dualview.app
import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private data class LaunchableApp(val label: String, val packageName: String)
    private val apps = mutableListOf<LaunchableApp>()
    private var first: LaunchableApp? = null
    private var second: LaunchableApp? = null
    private lateinit var firstLabel: TextView
    private lateinit var secondLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadApps()
        render()
    }

    @Suppress("DEPRECATION")
    private fun loadApps() {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        packageManager.queryIntentActivities(query, 0)
            .map { info: ResolveInfo -> LaunchableApp(info.loadLabel(packageManager).toString(), info.activityInfo.packageName) }
            .filter { it.packageName != packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .let { apps.addAll(it) }
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(16))
            setBackgroundColor(Color.rgb(9, 16, 30))
        }
        root.addView(TextView(this).apply {
            text = "DualView"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Two apps. One screen."
            textSize = 15f
            setTextColor(Color.rgb(160, 176, 199))
            setPadding(0, dp(4), 0, dp(20))
        })
        firstLabel = selectionCard("TOP / FIRST APP", first)
        root.addView(firstLabel)
        root.addView(actionButton("Choose first app") { showAppPicker(true) }, buttonParams())
        secondLabel = selectionCard("BOTTOM / SECOND APP", second)
        root.addView(secondLabel)
        root.addView(actionButton("Choose second app") { showAppPicker(false) }, buttonParams())
        root.addView(actionButton("Launch split screen") { launchPair() }.apply {
            setBackgroundColor(Color.rgb(22, 163, 110))
            setTextColor(Color.WHITE)
        }, buttonParams(dp(18)))
        root.addView(TextView(this).apply {
            text = "Split-screen availability depends on Android, your device manufacturer and app compatibility."
            textSize = 12f
            setTextColor(Color.rgb(160, 176, 199))
            setPadding(0, dp(16), 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun selectionCard(label: String, app: LaunchableApp?) =
        TextView(this).apply {
            text = label + "\n" + (app?.label ?: "No app selected")
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(Color.rgb(25, 39, 61))
        }

    private fun actionButton(value: String, action: () -> Unit) =
        Button(this).apply {
            text = value
            isAllCaps = false
            textSize = 15f
            setOnClickListener { action() }
        }

    private fun buttonParams(top: Int = 8) =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(52)).apply {
            setMargins(0, dp(top), 0, dp(14))
        }

    private fun showAppPicker(forFirst: Boolean) {
        val names = apps.map { it.label }.toTypedArray()
        if (names.isEmpty()) {
            Toast.makeText(this, "No launchable apps were found.", Toast.LENGTH_LONG).show()
            return
        }
        android.app.AlertDialog.Builder(this)
            .setTitle(if (forFirst) "Choose the first app" else "Choose the second app")
            .setItems(names) { _, which ->
                if (forFirst) first = apps[which] else second = apps[which]
                firstLabel.text = "TOP / FIRST APP\n" + (first?.label ?: "No app selected")
                secondLabel.text = "BOTTOM / SECOND APP\n" + (second?.label ?: "No app selected")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun launchPair() {
        val a = first
        val b = second
        if (a == null || b == null) {
            Toast.makeText(this, "Choose both apps first.", Toast.LENGTH_SHORT).show()
            return
        }
        if (a.packageName == b.packageName) {
            Toast.makeText(this, "Choose two different apps.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val firstIntent = packageManager.getLaunchIntentForPackage(a.packageName)
                ?: throw IllegalStateException("First app cannot be launched")
            firstIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(firstIntent)
            val secondIntent = packageManager.getLaunchIntentForPackage(b.packageName)
                ?: throw IllegalStateException("Second app cannot be launched")
            secondIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            startActivity(secondIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Android could not start split-screen automatically. Use Recent Apps and choose Split screen if available.", Toast.LENGTH_LONG).show()
        }
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
