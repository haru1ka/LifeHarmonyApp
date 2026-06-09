package com.example.lifeharmonyapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lifeharmonyapp.data.model.WheelScore

@Dao
interface WheelDao {

    // Используем REPLACE, чтобы при повторной записи оценки для той же сферы
    // старая запись заменялась на новую (удобно для сохранения баллов)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: WheelScore)

    // Твой старый метод (оставляем, чтобы ничего не сломать)
    @Query("SELECT * FROM wheel_scores_table WHERE userId = :userId AND date >= :startTime")
    suspend fun getScoresForUser(userId: Int, startTime: Long): List<WheelScore>

    // МЕТОД ДЛЯ ЗАГРУЗКИ: выбирает все оценки для конкретного пользователя.
    // Именно этот метод вызывается из BalanceViewModel для инициализации колеса.
    @Query("SELECT * FROM wheel_scores_table WHERE userId = :userId")
    suspend fun getAllScoresForUser(userId: Int): List<WheelScore>
}