package com.example.sampleuserapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

@Database(entities = [OrderEntity::class, OrderItemEntity::class, RemoteKey::class], version = 7)
abstract class AppDatabase : RoomDatabase() {
    abstract fun getOrderDao(): OrderDao
    abstract fun getRemoteKeyDao(): RemoteKeyDao

    companion object {
        fun create(context: Context): AppDatabase {
            val dbFile = context.applicationContext.getDatabasePath("sample_order_db")
            return Room.databaseBuilder<AppDatabase>(
                context = context.applicationContext,
                name = dbFile.absolutePath
            )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(true)
            .build()
        }
    }
}
