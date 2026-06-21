package com.example.repository

import com.example.database.dao.SummaryCardDao
import jakarta.inject.Inject
import com.example.database.dao.DiaryCardDao
import com.example.model.SummaryCard
import com.example.network.AppNetworkDataSource
import com.example.database.model.SummaryCardEntity
import com.example.database.model.asExternalModel
import com.example.network.model.SummaryTargetCard


interface SummaryCardRepository {
    suspend fun createSummaryCards(startDate: String, endDate: String): List<SummaryCard>
}

class SummaryCardRepositoryImpl @Inject constructor(
    private val summaryCardDao: SummaryCardDao,
    private val diaryCardDao: DiaryCardDao,
    private val appNetworkDataSource: AppNetworkDataSource,
): SummaryCardRepository {

    override suspend fun createSummaryCards(startDate: String, endDate: String): List<SummaryCard> {

        val summaryCards = summaryCardDao.getSummaryCardByDateRange(startDate, endDate)
        val diaryCards = diaryCardDao.getDiaryCardsByDateRange(startDate, endDate)
            .filter { !it.content.isNullOrBlank() }
        val summaryByCardId = summaryCards.associateBy { it.summaryCardId }
        val reusableSummaryCards = mutableListOf<SummaryCardEntity>()
        val targetCards = mutableListOf<SummaryTargetCard>()

        diaryCards.forEach { diaryCard ->
            val summaryCard = summaryByCardId[diaryCard.diaryCardId]
            if (summaryCard != null && summaryCard.createdTime >= diaryCard.updatedTime) {
                reusableSummaryCards += summaryCard
            } else {
                targetCards += SummaryTargetCard(
                    cardId = diaryCard.diaryCardId,
                    date = diaryCard.date,
                    emotionName = diaryCard.emotionName,
                    content = diaryCard.content.orEmpty().trim()
                )
            }
        }

        val newSummaryEntities = if (targetCards.isNotEmpty()) {
            appNetworkDataSource.summarize(targetCards).map {
                SummaryCardEntity(
                    summaryCardId = it.cardId,
                    date = it.date,
                    emotionName = it.emotionName,
                    keywords = it.keywords.joinToString(","),
                    createdTime = System.currentTimeMillis(),
                    synced = false
                )
            }
        } else {
            emptyList()
        }

        summaryCardDao.insertSummaryCards(newSummaryEntities)

        return (reusableSummaryCards + newSummaryEntities)
            .sortedWith(
                compareBy<SummaryCardEntity> { it.date }
                    .thenBy { it.emotionName }
            )
            .map { it.asExternalModel() }
    }
}