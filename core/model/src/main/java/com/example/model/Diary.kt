package com.example.model

data class Diary (
    val date: String,
    val satisfaction: Satisfaction,
    val diaryCard: List<DiaryCard> = emptyList(),
    val updatedTime: Long,
)