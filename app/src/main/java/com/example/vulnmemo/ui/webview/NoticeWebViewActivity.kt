package com.example.vulnmemo.ui.webview

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import com.example.vulnmemo.R

/**
 * 공지사항 또는 외부 페이지를 WebView로 보여주는 화면.
 *
 * [의도된 취약점: Insecure JavaScript Bridge + 검증 없는 URL 로드]
 * - javaScriptEnabled = true
 * - addJavascriptInterface(VulnJsBridge(...), "vulnBridge")
 * - EXTRA_URL로 전달받은 URL이 어떤 도메인인지 전혀 검증하지 않고 그대로 로드한다.
 *
 * 이 화면 자체는 지금 당장은 MainActivity에서 고정된 공지 URL로만 열리지만,
 * 다음 단계에서 만들 DeepLinkActivity가 외부에서 받은 임의의 url 파라미터를
 * 그대로 이 화면에 전달하게 되면, 공격자가 지정한 페이지가 로드되고
 * 그 페이지의 JS가 vulnBridge를 호출할 수 있게 된다.
 */

class NoticeWebViewActivity : AppCompatActivity() {
    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notice_webview)

        val webView = findViewById<WebView>(R.id.webViewNotice)

        // 의도된 취약점: 도메인 화이트리스트 없이 자바스크립트를 무조건 활성화
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        // 의도된 취약점: 네이티브 기능을 "vulnBridge"라는 이름으로 그대로 노출
        webView.addJavascriptInterface(VulnJsBridge(this), "vulnBridge")

        val url = intent.getStringExtra(EXTRA_URL) ?: DEFAULT_NOTICE_URL

        // 의도된 취약점: url이 신뢰 도메인인지 검증하지 않고 그대로 로드
        webView.loadUrl(url)
    }

    companion object {
        const val EXTRA_URL = "extra_url"
        private const val DEFAULT_NOTICE_URL = "https://developer.android.com"
    }
}