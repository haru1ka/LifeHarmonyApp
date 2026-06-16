package com.example.lifeharmonyapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishes_table")
data class Wish(
    @PrimaryKey
    val position: Int, // ID ячейки на карте
    val text: String,
    val sphere: String,
    val imagePath: String
)