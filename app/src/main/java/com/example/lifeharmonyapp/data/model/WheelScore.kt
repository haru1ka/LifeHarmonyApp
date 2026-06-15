package com.example.lifeharmonyapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wheel_scores_table")
data class WheelScore(
    @PrimaryKey val categoryName: String, // Теперь это первичный ключ, дубликаты исключены
    val score: Int,                       // Значение (баллы)
    val date: Long = System.currentTimeMillis() // Время последнего обновления
)