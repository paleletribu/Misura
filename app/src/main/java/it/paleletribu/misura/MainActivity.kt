package it.paleletribu.misura

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

private const val PAGINA = "https://paleletribu.github.io/misura/"
private const val HOST = "paleletribu.github.io"

class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private var richiesta: PermissionRequest? = null
    private var geoOrigin: String? = null
    private var geoCb: GeolocationPermissions.Callback? = null
    private var fileCb: ValueCallback<Array<Uri>>? = null

    private val permessi = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        richiesta?.let { rq ->
            if (r[Manifest.permission.CAMERA] == true || ok(Manifest.permission.CAMERA)) rq.grant(rq.resources) else rq.deny()
            richiesta = null
        }
        geoCb?.let { cb ->
            cb.invoke(geoOrigin, ok(Manifest.permission.ACCESS_FINE_LOCATION), false)
            geoCb = null
        }
    }

    private val scelta = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        fileCb?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res.resultCode, res.data))
        fileCb = null
    }

    private fun ok(p: String) = ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#1c1c1e"))
        setContentView(web)
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = false
            cacheMode = WebSettings.LOAD_DEFAULT
            setSupportZoom(false)
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest): Boolean {
                val u = r.url
                if (u.scheme == "intent") {
                    try {
                        startActivity(Intent.parseUri(u.toString(), Intent.URI_INTENT_SCHEME))
                    } catch (e: Exception) {
                        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://paleletribu.github.io/misura/ar.html"))) } catch (e2: Exception) {}
                    }
                    return true
                }
                if (u.host == HOST) return false
                try { startActivity(Intent(Intent.ACTION_VIEW, u)) } catch (e: Exception) {}
                return true
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                runOnUiThread {
                    if (request.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE) && !ok(Manifest.permission.CAMERA)) {
                        richiesta = request
                        permessi.launch(arrayOf(Manifest.permission.CAMERA))
                    } else request.grant(request.resources)
                }
            }
            override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
                if (ok(Manifest.permission.ACCESS_FINE_LOCATION)) callback.invoke(origin, true, false)
                else {
                    geoOrigin = origin; geoCb = callback
                    permessi.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                }
            }
            override fun onShowFileChooser(v: WebView, cb: ValueCallback<Array<Uri>>, p: FileChooserParams): Boolean {
                fileCb?.onReceiveValue(null)
                fileCb = cb
                return try { scelta.launch(p.createIntent()); true } catch (e: Exception) { fileCb = null; false }
            }
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (web.canGoBack()) web.goBack() else finish()
            }
        })
        if (savedInstanceState == null) web.loadUrl(PAGINA) else web.restoreState(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }
}
