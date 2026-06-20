package com.smscodereader.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CodeHistory::class], version = 1, exportSchema = false)
abstract class CodeHistoryDatabase : RoomDatabase() {

    abstract fun codeHistoryDao(): CodeHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: CodeHistoryDatabase? = null

        fun getInstance(context: Context): CodeHistoryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CodeHistoryDatabase::class.java,
                    "code_history_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
