package com.example.network.model

data class SummaryDailyEmotionKeyword(
    val cardId: Long,
    val date: String,
    val emotionName: String,
    val keywords: List<String>,
)