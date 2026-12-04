package com.example.gymapp

data class Workout(
    val idWorkout: Int = 0,
    val title: String,
    val exercises: String = "",
    val level: String,
    val iconResId: Int = R.mipmap.ic_launcher,
    val videoUrl: String = "",
    val completed: Boolean = false
)
