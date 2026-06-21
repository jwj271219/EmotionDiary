package com.example.model

data class Emotion(
    val emotionId: Int,
    val isActive: Boolean,
    val emotionName: String,
    val image: String?,
    val category: EmotionCategory,
    val createdTime: Long,
    val updatedTime: Long,
)
