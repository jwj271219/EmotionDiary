package com.example.network.retrofit

import jakarta.inject.Singleton
import jakarta.inject.Inject
import com.example.network.AppNetworkDataSource
import com.example.network.model.SummaryTargetCard
import com.example.network.model.SummaryDailyEmotionKeyword
import com.example.network.model.SummaryRequest

@Singleton
class RetrofitAppNetwork @Inject constructor(
    private val summaryApi: SummaryApi,
) : AppNetworkDataSource {

    override suspend fun summarize(
        cards: List<SummaryTargetCard>,
    ): List<SummaryDailyEmotionKeyword> {
        return summaryApi.summarize(
            SummaryRequest(cards = cards)
        ).results
    }
}