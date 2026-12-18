package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [WishlistEntity::class, BagItemEntity::class, OrderEntity::class, OrderItemEntity::class],
    version = 3,
    exportSchema = false
)
abstract class FashionDatabase : RoomDatabase() {
    abstract fun fashionDao(): FashionDao

    companion object {
        @Volatile
        private var INSTANCE: FashionDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bag_items ADD COLUMN customTitle TEXT")
                db.execSQL("ALTER TABLE bag_items ADD COLUMN customPriceInr INTEGER")
                db.execSQL("ALTER TABLE bag_items ADD COLUMN customImageBase64 TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `orders` (
                        `orderNumber` TEXT NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `itemCount` INTEGER NOT NULL,
                        `totalPayableInr` INTEGER NOT NULL,
                        `deliveryLabel` TEXT NOT NULL,
                        `paymentMethodTitle` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `orderedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`orderNumber`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `order_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `orderNumber` TEXT NOT NULL,
                        `productId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `priceInr` INTEGER NOT NULL,
                        `imageRes` INTEGER,
                        `imageBase64` TEXT,
                        `size` TEXT NOT NULL,
                        `colorName` TEXT NOT NULL,
                        `quantity` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): FashionDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FashionDatabase::class.java,
                    "maison_elise.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
