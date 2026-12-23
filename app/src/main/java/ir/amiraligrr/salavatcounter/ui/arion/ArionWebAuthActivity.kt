package ir.amiraligrr.salavatcounter.ui.arion

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.amiraligrr.arion.ARIONIdentity
import ir.amiraligrr.salavatcounter.MainActivity
import ir.amiraligrr.salavatcounter.R

/**
 * In-app browser used by Login with ARION.
 *
 * Android's system browser on some devices (for example the default browser on Genymotion)
 * ignores custom-scheme redirects, leaving the user stranded on the callback URL. Hosting the
 * official ARION authorization page in a WebView and forwarding the `arion-…://oauth/callback`
 * redirect to MainActivity keeps the standard OAuth 2.0 Authorization Code + PKCE S256 flow
 * intact while making the return reliable on every device.
 *
 * No ARION credentials are read, stored or injected here; the user types them only on the ARION
 * page exactly as in a system browser.
 */
class ArionWebAuthActivity : AppCompatActivity() {
    private var completed = false
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#090B14")
        window.navigationBarColor = Color.parseColor("#090B14")
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#090B14"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#111424"))
            setPadding(dp(18), dp(8), dp(10), dp(8))
        }
        val title = TextView(this).apply {
            text = getString(R.string.arion_sign_in)
            setTextColor(Color.parseColor("#F5F5FA"))
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val close = TextView(this).apply {
            text = getString(R.string.nav_close)
            setTextColor(Color.parseColor("#C084FC"))
            textSize = 14f
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setOnClickListener { cancelAndFinish() }
        }
        topBar.addView(title)
        topBar.addView(close)
        root.addView(
            topBar,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )

        val content = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
        }
        val progress = ProgressBar(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER,
            )
        }
        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setBackgroundColor(Color.parseColor("#F7F8FC"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    return handleRedirect(request.url)
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    return handleRedirect(Uri.parse(url))
                }

                override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                    if (handleRedirect(Uri.parse(url))) return
                    progress.visibility = View.VISIBLE
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    progress.visibility = View.GONE
                }
            }
        }
        content.addView(webView)
        content.addView(progress)
        root.addView(content)
        setContentView(root)

        val authUrl = intent.getStringExtra(EXTRA_AUTH_URL)
        if (authUrl.isNullOrBlank()) {
            cancelAndFinish()
            return
        }
        webView.loadUrl(authUrl)
    }

    private fun handleRedirect(uri: Uri): Boolean {
        if (uri.scheme != REDIRECT_SCHEME || uri.host != REDIRECT_HOST || uri.path != REDIRECT_PATH) {
            return false
        }
        if (completed) return true
        completed = true
        val redirect = Intent(Intent.ACTION_VIEW, uri).apply {
            setClass(this@ArionWebAuthActivity, MainActivity::class.java)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(redirect)
        finish()
        return true
    }

    private fun cancelAndFinish() {
        if (!completed) {
            completed = true
            runCatching { ARIONIdentity.cancelLogin() }
        }
        finish()
    }

    override fun onDestroy() {
        if (!completed && isFinishing) {
            completed = true
            runCatching { ARIONIdentity.cancelLogin() }
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_AUTH_URL = "auth_url"
        const val REDIRECT_SCHEME = "arion-ir.amiraligrr.salavatcounter"
        const val REDIRECT_HOST = "oauth"
        const val REDIRECT_PATH = "/callback"
    }
}
