package com.example.vulnmemo.ui.webview

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * 공지사항/외부 페이지 WebView 화면.
 * [의도된 취약점] JavaScript 활성화 + addJavascriptInterface 노출 예정.
 * TODO: WebView 설정, vulnBridge JS interface 구현 예정.
 */

class NoticeWebViewActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // TODO: setContentView(R.layout.activity_notice_webview)
    }
}