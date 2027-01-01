package com.alsayyid.lammatv
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private val baseBoardUrl = "https://lamma-habayeb.web.app/?view=board"
    private val prefsName = "lamma_tv_prefs"
    private val keyRoomPin = "room_pin"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#040914"))
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#040914"))
            isFocusable = true
            isFocusableInTouchMode = true
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mediaPlaybackRequiresUserGesture = false
                loadWithOverviewMode = true
                useWideViewPort = true
            }
        }

        root.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        setContentView(root)

        val savedPin = getSavedPin()
        if (savedPin.length == 4) {
            loadRoom(savedPin)
        } else {
            promptForPin()
        }
    }

    private fun getSavedPin(): String {
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        return prefs.getString(keyRoomPin, "") ?: ""
    }

    private fun savePin(pin: String) {
        getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(keyRoomPin, pin)
            .apply()
    }

    private fun loadRoom(pin: String) {
        val url = if (pin.length == 4) {
            "$baseBoardUrl&room=$pin"
        } else {
            baseBoardUrl
        }
        webView.loadUrl(url)
    }

    private fun promptForPin() {
        val input = EditText(this).apply {
            hint = "أدخل رمز الغرفة (4 أرقام)"
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(InputFilter.LengthFilter(4))
            setText(getSavedPin())
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            textSize = 24f
        }

        AlertDialog.Builder(this)
            .setTitle("لمة حبايب — ربط شاشة العرض")
            .setMessage("أدخل رمز الغرفة PIN المكوّن من 4 أرقام الظاهر في الآيفون:")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("اتصال") { _, _ ->
                val pin = input.text.toString().trim()
                if (pin.length == 4) {
                    savePin(pin)
                }
                loadRoom(pin)
            }
            .setNegativeButton("فتح بدون رمز") { _, _ ->
                loadRoom("")
            }
            .show()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            promptForPin()
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun hideSystemBars() {
        val decorView = window?.decorView ?: return
        decorView.post {
            if (isFinishing || isDestroyed) return@post
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val controller = runCatching { window.insetsController }.getOrNull() ?: return@post
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                @Suppress("DEPRECATION")
                decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        webView.onResume()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }
}