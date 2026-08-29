package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.MathDao
import com.example.data.entity.HistoryRecordEntity
import com.example.data.entity.UserProgressEntity

@Database(
    entities = [UserProgressEntity::class, HistoryRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MathDatabase : RoomDatabase() {
    abstract fun mathDao(): MathDao

    companion object {
        @Volatile
        private var INSTANCE: MathDatabase? = null

        fun getDatabase(context: Context): MathDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MathDatabase::class.java,
                    "maths_junior_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
