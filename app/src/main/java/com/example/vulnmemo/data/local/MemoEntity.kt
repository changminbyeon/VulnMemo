package com.example.vulnmemo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 메모 테이블 정의.
 *
 * [의도된 취약점: Insecure Local Storage]
 * Room은 내부적으로 SQLite를 평문 그대로 사용한다. SQLCipher 등 암호화 계층을
 * 적용하지 않았으므로, 단말의 /data/data/<package>/databases/vulnmemo.db 파일을
 * 직접 열어보면 메모 내용이 그대로 노출된다.
 */

@Entity(tableName = "memo")
data class MemoEntity (
	@PrimaryKey(autoGenerate = true)
	val id: Long = 0,
	val title: String,
	val content: String,
	val createdAt: Long = System.currentTimeMillis(),
	val updatedAt: Long = System.currentTimeMillis()
)