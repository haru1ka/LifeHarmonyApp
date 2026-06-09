package com.example.lifeharmonyapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.lifeharmonyapp.data.User

@Entity(
    tableName = "wheel_scores_table",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WheelScore(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,         // ID текущего пользователя
    val categoryName: String, // Название сферы
    val score: Int,           // Значение 1-10
    val date: Long            // Дата в миллисекундах
)