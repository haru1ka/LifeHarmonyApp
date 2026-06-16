package com.example.lifeharmonyapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lifeharmonyapp.data.model.WheelScore

@Dao
interface WheelDao {
    // Теперь при вставке Room ищет запись с таким же categoryName.
    // Если находит — заменяет старую оценку на новую.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveScores(scores: List<WheelScore>)

    @Query("SELECT * FROM wheel_scores_table")
    suspend fun getLatestScores(): List<WheelScore>
}