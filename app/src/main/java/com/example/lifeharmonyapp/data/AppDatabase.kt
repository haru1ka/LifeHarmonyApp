package com.example.lifeharmonyapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lifeharmonyapp.data.model.WheelScore
import com.example.lifeharmonyapp.data.model.Wish // Импорт новой модели

@Database(
    entities = [User::class, WheelScore::class, Wish::class], // Добавили Wish
    version = 4, // Увеличили версию
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun wheelDao(): WheelDao
    abstract fun wishDao(): WishDao // Добавили доступ к WishDao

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
                    // fallbackToDestructiveMigration удалит данные при обновлении версии.
                    // Если данные нужно сохранять, в будущем нужно будет прописать Migration
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}