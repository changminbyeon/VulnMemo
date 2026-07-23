package com.example.vulnmemo.ui.memo

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.vulnmemo.R
import com.example.vulnmemo.data.local.AppDatabase
import com.example.vulnmemo.data.local.MemoEntity
import com.example.vulnmemo.data.repository.MemoRepository
import kotlinx.coroutines.launch

/**
 * 메모 작성/수정 화면.
 *
 * [의도된 취약점: Exported Component]
 * AndroidManifest.xml에서 이 Activity는 android:exported="true"로 선언되어 있고,
 * MainActivity의 로그인 체크를 거치지 않고도 외부(ADB, 다른 앱)에서 직접 실행될 수 있다.
 * 예:
 *     adb shell am start -n com.example.vulnmemo/.ui.memo.MemoActivity --el memo_id
 1
 * 이 코드는 의도적으로 세션/권한 검사를 하지 않는다.
 */

class MemoActivity : AppCompatActivity() {

    private lateinit var repository: MemoRepository
    private var currentMemo: MemoEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_memo)

        val memoDao = AppDatabase.getInstance(this).memoDao()
        repository = MemoRepository(memoDao)

        val etTitle = findViewById<EditText>(R.id.etMemoTitle)
        val etContent = findViewById<EditText>(R.id.etMemoContent)
        val btnSave = findViewById<Button>(R.id.btnSaveMemo)
        val btnDelete = findViewById<Button>(R.id.btnDeleteMemo)

        // 로그인 여부와 무관하게, 전달받은 memo_id로 기존 메모를 그대로 불러온다.
        // 정상 흐름에서는 MainActivity를 거쳐 넘어오지만, exported=true이므로
        // 외부에서 memo_id만 알면 이 화면에 바로 진입해 남의 메모를 열람/수정할 수 있다.

        val memoId = intent.getLongExtra(EXTRA_MEMO_ID, -1L)
        if (memoId != -1L) {
            lifecycleScope.launch {
                val memo = repository.getMemoById(memoId)
                currentMemo = memo
                memo?.let {
                    etTitle.setText(it.title)
                    etContent.setText(it.content)
                }
            }
            btnDelete.visibility = android.view.View.VISIBLE
        } else {
            btnDelete.visibility = android.view.View.GONE
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString()
            val content = etContent.text.toString()

            if (title.isBlank()) {
                etTitle.error = "제목을 입력하세요"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existing = currentMemo
                if (existing != null) {
                    repository.updateMemo(
                        existing.copy(
                            title = title,
                            content = content,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                } else {
                    repository.saveMemo(
                        MemoEntity(title = title, content = content)
                    )
                }
                finish()
            }
        }

        btnDelete.setOnClickListener {
            val existing = currentMemo
            if (existing != null) {
                lifecycleScope.launch {
                    repository.deleteMemo(existing)
                    finish()
                }
            }
        }
    }
    companion object {
        const val EXTRA_MEMO_ID = "extra_memo_id"
    }
}