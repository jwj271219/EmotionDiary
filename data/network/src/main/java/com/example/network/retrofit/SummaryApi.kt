package com.example.network.retrofit

import com.example.network.model.SummaryRequest
import com.example.network.model.SummaryResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface SummaryApi {
    @POST("summary")
    suspend fun summarize(
        @Body request: SummaryRequest,
    ): SummaryResponse
}