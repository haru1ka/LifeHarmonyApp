package com.example.lifeharmonyapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lifeharmonyapp.data.model.Wish
import com.example.lifeharmonyapp.data.model.WheelScore // 1. Импорт новой модели
import com.example.lifeharmonyapp.data.User
import com.example.lifeharmonyapp.data.UserDao

// 2. Добавили WheelScore в entities и подняли версию до 4
@Database(entities = [User::class, Wish::class, WheelScore::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun wishDao(): WishDao
    abstract fun wheelDao(): WheelDao // 3. Метод доступа к новому DAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "life_harmony_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}