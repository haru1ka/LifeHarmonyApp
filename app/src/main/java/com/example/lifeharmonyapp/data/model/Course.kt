package com.example.lifeharmonyapp.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Lesson(
    val id: String,
    val title: String,
    val isLocked: Boolean,
    val isCompleted: Boolean = false
) : Parcelable
@Parcelize
data class Course(
    val id: String = "",
    val title: String,
    val description: String,
    val sphereType: String,
    val imageUrl: String = "",
    val imageResId: Int? = null,
    val videoUrl: String = "",
    val isApproved: Boolean = false,
    var isStarted: Boolean = false,
    val listImageResId: Int,
    val detailImageResId: Int,
    val lessons: List<Lesson> = emptyList()

) : Parcelable{val isCompleted: Boolean
    get() = lessons.isNotEmpty() && lessons.all { it.isCompleted }}

