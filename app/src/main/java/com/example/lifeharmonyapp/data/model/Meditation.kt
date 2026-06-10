package com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Meditation(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val audioResId: Int,
    val imageResId: Int,
    val description: String,
    val benefits: String,
    val sphereType: String,
    val authorName: String,
    val authorAvatarResId: Int
) : Parcelable