package com.example.vulnmemo.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.vulnmemo.R
import com.example.vulnmemo.data.prefs.SessionManager
import com.example.vulnmemo.service.ExportService
import com.example.vulnmemo.ui.login.LoginActivity

/**
 * 설정 화면: 로그아웃, 테스트 서버 URL 변경, 데이터 내보내기/백업/복원.
 */

class SettingsActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        sessionManager = SessionManager(this)

        val etServerUrl = findViewById<EditText>(R.id.etServerUrl)
        val btnSaveServerUrl = findViewById<Button>(R.id.btnSaveServerUrl)
        val btnExport = findViewById<Button>(R.id.btnExportFromSettings)
        val btnRestore = findViewById<Button>(R.id.btnRestoreFromSettings)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        etServerUrl.setText(sessionManager.getServerUrl())

        btnSaveServerUrl.setOnClickListener {
            val newUrl = etServerUrl.text.toString()
            // 의도적으로 URL 형식/스킴 검증을 하지 않는다.
            sessionManager.setServerUrl(newUrl)
            Toast.makeText(this, "서버 URL이 저장되었습니다",
                Toast.LENGTH_SHORT).show()
        }

        btnExport.setOnClickListener {
            val intent = Intent(this, ExportService::class.java)
            intent.putExtra(ExportService.EXTRA_ACTION,ExportService.ACTION_EXPORT)
            intent.putExtra(ExportService.EXTRA_EXPORT_PATH, backupFilePath())
            startService(intent)
            Toast.makeText(this, "백업을 시작했습니다", Toast.LENGTH_SHORT).show()
        }

        btnRestore.setOnClickListener {
            val intent = Intent(this, ExportService::class.java)
            intent.putExtra(ExportService.EXTRA_ACTION,ExportService.ACTCION_RESTORE)
            intent.putExtra(ExportService.EXTRA_EXPORT_PATH, backupFilePath())
            startService(intent)
            Toast.makeText(this, "복원을 시작했습니다", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            sessionManager.logout()
            val loginIntent = Intent(this, LoginActivity::class.java)
            loginIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(loginIntent)
            finish()
        }
    }
    private fun backupFilePath(): String = "${getExternalFilesDir(null)}/vulnmemo_export.txt"
}