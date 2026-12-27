package com.climbcoach.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val captureRequest = 4101
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderDashboard()
    }

    private fun renderDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(26), dp(20), dp(20))
            setBackgroundColor(0xFFF8FAFC.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(this).apply {
            text = "CLIMB AI COACH"
            textSize = 25f
            setTextColor(0xFF0F172A.toInt())
            setPadding(0, 0, 0, dp(5))
        }
        val subtitle = TextView(this).apply {
            text = "Live draft observer · Android prototype 0.3.0"
            textSize = 14f
            setTextColor(0xFF475569.toInt())
        }
        statusText = TextView(this).apply {
            text = "Status: not observing\n\nScreen capture and overlay permissions are requested only when you start observation."
            textSize = 15f
            setTextColor(0xFF334155.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(0xFFE2E8F0.toInt())
        }
        content.addView(title)
        content.addView(subtitle, marginParams(bottom = 18))
        content.addView(section("OBSERVATION"))
        content.addView(statusText, marginParams(bottom = 12))
        val prefs = getSharedPreferences("coach", MODE_PRIVATE)
        listOf("url" to "Server URL (https://...)", "key" to "API key").forEach { (name, label) ->
            content.addView(android.widget.EditText(this).apply {
                hint = label
                setSingleLine()
                setText(prefs.getString(name, ""))
                setTextColor(0xFF0F172A.toInt())
                addTextChangedListener(object : android.text.TextWatcher {
                    override fun afterTextChanged(s: android.text.Editable) { prefs.edit().putString(name, s.toString().trim()).apply() }
                    override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                    override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                })
            })
        }
        content.addView(actionButton("Start observing", 0xFF166534.toInt()) { startObservation() }, marginParams(bottom = 8))
        content.addView(actionButton("Stop observing", 0xFF991B1B.toInt()) { stopObservation() }, marginParams(bottom = 18))
        content.addView(section("DASHBOARD"))
        content.addView(infoCard("Draft recognition", "On-device OCR now detects the 20-action draft counter, visible action label, countdown, and Icon names shown in the picker. You record picks and bans on the panel; recommendations come from your server."), marginParams(bottom = 10))
        content.addView(infoCard("Opponent predictions", "The analysis engine can rank plausible enemy Icons, but predictions are not calibrated yet. Match results alone help evaluate outcomes; draft-by-draft history is needed to learn enemy pick habits."), marginParams(bottom = 10))
        content.addView(infoCard("Strategy coach", "The screen reader now recognizes all eleven tactics labels and can extract visible values. Only the first four controls have fully observed option lists so far; other selectors need screenshots."), marginParams(bottom = 10))
        content.addView(TextView(this).apply {
            text = "Privacy: screen capture starts only after your explicit Android consent. OCR runs on-device; captured frames and OCR text are never uploaded; only your recorded draft is sent to your server. The assistant never taps, bans, picks, or otherwise controls Climb."
            textSize = 12f
            setTextColor(0xFF64748B.toInt())
            setPadding(0, dp(18), 0, dp(12))
        })
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun startObservation() {
        if (!Settings.canDrawOverlays(this)) {
            statusText.text = "Status: overlay permission required. Enable 'Display over other apps', then return and tap Start observing."
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            return
        }
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), captureRequest)
    }

    @Deprecated("Uses the platform activity result callback for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != captureRequest) return
        if (resultCode != RESULT_OK || data == null) {
            statusText.text = "Status: screen capture was not approved. No observation is running."
            return
        }
        val capture = Intent(this, ScreenCaptureService::class.java).apply {
            putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
            putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
        }
        startForegroundService(capture)
        startService(Intent(this, OverlayService::class.java))
        statusText.text = "Status: observing. Open Climb, tap Expand on the panel and record each ban and pick."
    }

    private fun stopObservation() {
        stopService(Intent(this, ScreenCaptureService::class.java))
        stopService(Intent(this, OverlayService::class.java))
        statusText.text = "Status: not observing"
    }

    private fun section(text: String) = TextView(this).apply {
        this.text = text
        textSize = 12f
        setTextColor(0xFF64748B.toInt())
        setPadding(0, dp(12), 0, dp(8))
    }

    private fun infoCard(heading: String, description: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(13), dp(14), dp(13))
        setBackgroundColor(0xFFFFFFFF.toInt())
        addView(TextView(this@MainActivity).apply {
            text = heading
            textSize = 16f
            setTextColor(0xFF0F172A.toInt())
        })
        addView(TextView(this@MainActivity).apply {
            text = description
            textSize = 13f
            setTextColor(0xFF475569.toInt())
            setPadding(0, dp(5), 0, 0)
        })
    }

    private fun actionButton(label: String, color: Int, onClick: () -> Unit) = Button(this).apply {
        text = label
        setTextColor(0xFFFFFFFF.toInt())
        setBackgroundColor(color)
        setOnClickListener { onClick() }
        isAllCaps = false
    }

    private fun marginParams(bottom: Int) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = dp(bottom) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
