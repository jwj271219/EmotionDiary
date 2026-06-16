package com.example.model

data class DiaryCard(
    val diaryCardId: Long,
    val emotionName: String,
    val content: String?,
    val createdTime: Long,
    val updatedTime: Long,
)
