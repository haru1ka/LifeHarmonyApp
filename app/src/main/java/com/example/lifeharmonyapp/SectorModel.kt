package com.example.lifeharmonyapp

data class Sector(
    val title: String,
    val questions: List<String>,
    val description: String,
    var score: Int = 7,
    val startAngle: Float,
    val iconResId: Int,
    val iconWidthDp: Int = 22,  // Ширина в dp
    val iconHeightDp: Int = 28  // Высота в dp
)