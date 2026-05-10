package com.example.lifeharmonyapp

data class Sector(
    val title: String,
    val questions: List<String>,
    val description: String,
    var score: Int = 5,
    val startAngle: Float,
    val iconResId: Int
)