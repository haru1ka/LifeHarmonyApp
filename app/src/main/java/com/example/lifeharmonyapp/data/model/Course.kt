package com.example.lifeharmonyapp.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Course(
    val id: String = "",
    val title: String,
    val description: String,
    val sphereType: String,
    val imageUrl: String = "",
    val imageResId: Int? = null,
    val videoUrl: String = "",
    val isApproved: Boolean = false // Удалили русский текст, теперь здесь всё чисто
) : Parcelable