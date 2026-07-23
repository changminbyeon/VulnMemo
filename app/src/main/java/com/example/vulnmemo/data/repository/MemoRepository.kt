package com.example.vulnmemo.data.repository

import com.example.vulnmemo.data.local.MemoDao
import com.example.vulnmemo.data.local.MemoEntity
import kotlinx.coroutines.flow.Flow

class MemoRepository(private val memoDao: MemoDao) {

    fun getAllMemos(): Flow<List<MemoEntity>> = memoDao.getAllMemos()

    suspend fun getMemoById(id: Long): MemoEntity? = memoDao.getMemoById(id)

    suspend fun  saveMemo(memo: MemoEntity): Long = memoDao.insertMemo(memo)

    suspend fun  updateMemo(memo: MemoEntity) = memoDao.updateMemo(memo)

    suspend fun  deleteMemo(memo: MemoEntity) = memoDao.deleteMemo(memo)

    /**
     * 백업 파일에서 파싱한 메모 목록을 그대로 DB에 삽입한다.
     *
     * [의도된 취약점: 백업 데이터 무결성 검증 없음]
     * - 백업 파일이 실제로 이 앱이 만든 것인지(서명, 체크섬 등) 전혀 확인하지 않는다.
     * - 파싱된 title/content 값에 대한 크기 제한, 형식 검증도 없다.
     * - 즉, 공격자가 조작된 백업 파일을 만들어 복원시키면 임의의 메모 데이터를
     *   주입할 수 있다 (Data Injection / 위조 백업 복원 취약점).
     */
    suspend fun restoreMemos(memos: List<MemoEntity>) {
        memos.forEach { memo ->
            memoDao.insertMemo(memo.copy(id = 0))   // 기존 id 무시하고 새로 삽입
        }
    }
}
