// MainActivity.kt
package com.github.yeungluhyun.homenest

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {

    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 注册返回键回调（优先级最高）
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // 完全交给 JS 处理，不执行默认返回
                webView?.evaluateJavascript(
                    """
                    (function() {
                        var event = document.createEvent('Event');
                        event.initEvent('nativeBack', true, true);
                        document.dispatchEvent(event);
                        
                        if (typeof onNativeBack === 'function') {
                            onNativeBack();
                        }
                    })()
                    """.trimIndent()
                ) { _ ->
                    // 什么都不做，不调用 finish()
                }
            }
        })
        setContent {
            WebViewScreen(
                url = "http://192.168.3.12",
                onWebViewCreated = { webView = it }
            )
        }
    }

}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(
    url: String,
    onWebViewCreated: (WebView) -> Unit
) {
    val context = LocalContext.current

    val webView = remember {
        WebView(context).apply {
            settings.apply {
                javaScriptEnabled = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                domStorageEnabled = true

                // 允许明文流量（HTTP）
                // 需要在 AndroidManifest.xml 中配置 android:usesCleartextTraffic="true"
                // 或 network_security_config.xml
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean = false
            }

            webChromeClient = WebChromeClient()

            // 添加 JS 接口（可选，用于双向通信）
            addJavascriptInterface(WebAppInterface(), "Android")

            loadUrl(url)
        }
    }

    // 回调 WebView 实例给 Activity
    onWebViewCreated(webView)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize()
        )
    }
}

// JS 接口类（可选，用于 Android 调用 JS 或 JS 调用 Android）
class WebAppInterface {
    @JavascriptInterface
    fun showToast(message: String) {
        // 处理 JS 调用
    }
}