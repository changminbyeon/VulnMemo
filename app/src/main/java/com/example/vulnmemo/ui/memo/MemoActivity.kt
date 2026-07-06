package com.example.vulnmemo.ui.memo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * 메모 작성/수정 화면.
 * [의도된 취약점] exported=true, 로그인 절차 없이 외부에서 직접 호출 가능.
 * TODO: Room 기반 메모 CRUD 구현 예정.
 */

class MemoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // TODO: setContentView(R.layout.activity_memo)
    }
}