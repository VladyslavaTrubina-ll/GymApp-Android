package com.example.gymapp

data class Workout(
    val title: String,
    val exercises: String = "",
    val level: String,
    val iconResId: Int = R.mipmap.ic_launcher,
    val videoUrl: String = ""
)
