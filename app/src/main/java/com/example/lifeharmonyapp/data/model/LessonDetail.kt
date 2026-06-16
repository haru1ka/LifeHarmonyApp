package com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model

sealed class LessonBlock {
    data class Video(val videoUrl: String, val title: String) : LessonBlock()
    data class Text(val content: String) : LessonBlock()
    data class Material(val name: String, val url: String) : LessonBlock()
}

data class LessonDetail(
    val id: String,
    val title: String,
    val blocks: List<LessonBlock>,
    val homework: String
)