package com.example.network

import com.example.network.model.SummaryTargetCard
import com.example.network.model.SummaryDailyEmotionKeyword

interface AppNetworkDataSource {
    suspend fun summarize(cards: List<SummaryTargetCard>): List<SummaryDailyEmotionKeyword>
}