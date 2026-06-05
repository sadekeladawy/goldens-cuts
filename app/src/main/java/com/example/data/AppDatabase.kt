package com.example.data

import android.content.Context
import androidx.room.*

@Database(
    entities = [
        UserEntity::class,
        BarberProfileEntity::class,
        ServiceEntity::class,
        BookingEntity::class,
        WorkingHoursEntity::class,
        FavoriteBarberEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun barberShopDao(): BarberShopDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "barber_shop_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
