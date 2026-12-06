package com.masroofi.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TransactionEntity::class], version = 1, exportSchema = false)
abstract class MasroofiDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile private var instance: MasroofiDatabase? = null

        fun getInstance(context: Context): MasroofiDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MasroofiDatabase::class.java,
                "masroofi.db"
            ).build().also { instance = it }
        }
    }
}
