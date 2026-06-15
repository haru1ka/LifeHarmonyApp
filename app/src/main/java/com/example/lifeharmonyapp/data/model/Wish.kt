package com.example.lifeharmonyapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishes_table")
data class Wish(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val position: Int,      // Слот 0-8 (для сетки 3x3)
    val text: String,       // Текст желания
    val sphere: String,     // Сфера (например, "Здоровье")
    val imagePath: String   // Путь к картинке
)