package com.example.vulnmemo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * [의도된 취약점] Room.databaseBuilder에 SupportFactory(SQLCipher) 등 암호화 옵션을
 * 전혀 적용하지 않았다. 실제 서비스라면 반드시 DB 암호화를 적용해야 한다.
 */

@Database(entities = [MemoEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memoDao() : MemoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized((this)) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build()
                INSTANCE = instance
                instance
            }
        }

        private const val DATABASE_NAME = "vulnmemo.db"
    }
}