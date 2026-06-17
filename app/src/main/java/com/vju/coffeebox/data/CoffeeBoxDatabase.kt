package com.vju.coffeebox.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CoffeeBox::class, BookingHistory::class], version = 3, exportSchema = false)

abstract class CoffeeBoxDatabase : RoomDatabase() {
    abstract fun coffeeBoxDao(): CoffeeBoxDao

    companion object {
        @Volatile
        private var Instance: CoffeeBoxDatabase? = null

        fun getDatabase(context: Context): CoffeeBoxDatabase {
            return Instance ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CoffeeBoxDatabase::class.java,
                    "coffee_box_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                Instance = instance
                instance
            }
        }
    }
}