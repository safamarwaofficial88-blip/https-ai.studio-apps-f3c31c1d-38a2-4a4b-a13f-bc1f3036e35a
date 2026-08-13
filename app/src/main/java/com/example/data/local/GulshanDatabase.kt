package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CakeOrder
import com.example.data.model.ShopStock

@Database(
    entities = [CakeOrder::class, ShopStock::class],
    version = 1,
    exportSchema = false
)
abstract class GulshanDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
    abstract fun stockDao(): StockDao

    companion object {
        @Volatile
        private var INSTANCE: GulshanDatabase? = null

        fun getDatabase(context: Context): GulshanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GulshanDatabase::class.java,
                    "gulshan_factory_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
