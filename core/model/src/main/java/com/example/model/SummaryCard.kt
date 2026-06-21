package com.example.model

data class SummaryCard(
    val summaryCardId: Long = 0,
    val date: String,
    val emotionName: String,
    val keywords: List<String>,
    val createdTime: Long,
    val synced: Boolean,
)