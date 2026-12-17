package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WishlistEntity::class, BagItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FashionDatabase : RoomDatabase() {
    abstract fun fashionDao(): FashionDao

    companion object {
        @Volatile
        private var INSTANCE: FashionDatabase? = null

        fun getInstance(context: Context): FashionDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FashionDatabase::class.java,
                    "maison_elise.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
