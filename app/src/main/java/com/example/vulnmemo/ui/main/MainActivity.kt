package com.example.vulnmemo.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vulnmemo.R
import com.example.vulnmemo.data.local.AppDatabase
import com.example.vulnmemo.data.prefs.SessionManager
import com.example.vulnmemo.data.repository.MemoRepository
import com.example.vulnmemo.service.ExportService
import com.example.vulnmemo.ui.login.LoginActivity
import com.example.vulnmemo.ui.memo.MemoActivity
import com.example.vulnmemo.ui.settings.SettingsActivity
import com.example.vulnmemo.ui.webview.NoticeWebViewActivity
import kotlinx.coroutines.launch


/**
 * 로그인 성공 후 진입하는 메인 화면.
 * 메모 목록을 조회하고, 새 메모 작성 / 공지사항 보기 / 데이터 내보내기로 이동한다.
 */

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var repository: MemoRepository
    private lateinit var adapter: MemoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)

        // 세션이 없는 상태로 MainActivity에 직접 진입한 경우 (예: exported 우회 시도)
        // 방어적으로 로그인 화면으로 되돌린다. 다만 MemoActivity 자체는 별도로 exported=true라
        // 이 방어 로직을 거치지 않고도 직접 호출될 수 있다는 점이 이 프로젝트의 취약점 포인트다.

        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val memoDao = AppDatabase.getInstance(this) .memoDao()
        repository = MemoRepository(memoDao)

        var recyclerView = findViewById<RecyclerView>(R.id.rvMemoList)
        adapter = MemoAdapter { memo ->
            val intent = Intent(this, MemoActivity::class.java)
            intent.putExtra(MemoActivity.EXTRA_MEMO_ID, memo.id)
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        observeMemos()

        findViewById<Button>(R.id.btnNewMemo).setOnClickListener {
            startActivity(Intent(this, MemoActivity::class.java))
        }

        findViewById<Button>(R.id.btnNotice).setOnClickListener {
            val intent = Intent(this, NoticeWebViewActivity::class.java)
            intent.putExtra(NoticeWebViewActivity.EXTRA_URL, "https://example.com/notice")
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnExport).setOnClickListener {
            val intent = Intent(this, ExportService::class.java)
            intent.putExtra(
                ExportService.EXTRA_EXPORT_PATH,
                "${getExternalFilesDir(null)}/vulnmemo_export.txt"
            )
            startService(intent)
            Toast.makeText(this, "내보내기를 시작했습니다", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun observeMemos() {
        lifecycleScope.launch {
            repository.getAllMemos().collect { memos ->
                adapter.submitList(memos)
            }
        }
    }
}