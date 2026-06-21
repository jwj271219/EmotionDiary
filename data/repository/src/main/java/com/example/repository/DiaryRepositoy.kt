package com.example.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.database.dao.DiaryCardDao
import com.example.database.dao.DiaryDao
import com.example.database.model.asEntity
import com.example.database.model.asExternalModel
import com.example.model.Diary
import com.example.model.DiaryCard
import com.example.model.Satisfaction
import com.example.model.SortOrder
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface DiaryRepository {
    fun getDiaryByDateRange(startDate: String, endDate: String): Flow<List<Diary>>
    suspend fun createDiary(date: String, satisfaction: Satisfaction)
    suspend fun getDiaryCardsByDate(date: String): List<DiaryCard>
    suspend fun saveDiary(date: String, satisfaction: Satisfaction, diaryCards: List<DiaryCard>)

    suspend fun createDiaryCard(emotionName: String, date: String): DiaryCard

    suspend fun deleteDiaryCard(cardId: Long)
    fun getDiariesPaged(sortOrder: SortOrder, satisfaction: Satisfaction?, searchQuery: String): Flow<PagingData<Diary>>
    suspend fun getRandomDiaries(satisfaction: Satisfaction?): List<Diary>
    suspend fun getDiarySatisfactionByDate(date: String): Satisfaction
}

class DiaryRepositoryImpl @Inject constructor(
    private val diaryDao:DiaryDao,
    private val diaryCardDao: DiaryCardDao
): DiaryRepository {


    //날짜가 startDate와 endDate 사이인 일기 조회
    override  fun getDiaryByDateRange(startDate: String, endDate: String): Flow<List<Diary>> {
        return diaryDao.getDiaryByDateRange(startDate, endDate)
            .map{ list -> list.map { it.asExternalModel() } }
    }


    //일기 생성
    override suspend fun createDiary(date: String, satisfaction: Satisfaction) {
        diaryDao.insertDiary(
            Diary(
                date = date,
                satisfaction = satisfaction,
                updatedTime= System.currentTimeMillis()
            ).asEntity(synced = false)
        )
    }


    //date로 일기 카드 조회
    override suspend fun getDiaryCardsByDate(date: String): List<DiaryCard> {
        return diaryCardDao.getDiaryCardsByDate(date).map { entity -> entity.asExternalModel() }
    }


    //일기 저장
    override suspend fun saveDiary(date: String, satisfaction: Satisfaction, diaryCards: List<DiaryCard>) {
        diaryDao.updateDiary(
            Diary(
                date = date,
                satisfaction = satisfaction,
                updatedTime = System.currentTimeMillis()
            ).asEntity(synced = false)
        )

        diaryCardDao.updateDiaryCards(
            diaryCards.map { entity ->
                entity.asEntity(date = date, synced = false)
            }
        )
    }


    //일기 카드 생성
    override suspend fun createDiaryCard(emotionName: String, date: String): DiaryCard {
        val newCard = diaryCardDao.insertDiaryCard(
            DiaryCard(
                diaryCardId = 0,
                createdTime = System.currentTimeMillis(),
                updatedTime = System.currentTimeMillis(),
                emotionName = emotionName,
                content = null,
            ).asEntity(date = date, synced = false)
        )

        return DiaryCard(
            diaryCardId = newCard,
            createdTime = System.currentTimeMillis(),
            updatedTime = System.currentTimeMillis(),
            emotionName = emotionName,
            content = null,
        )
    }


    //일기 카드 삭제
    override suspend fun deleteDiaryCard(cardId: Long) {
        diaryCardDao.deleteDiaryCard(cardId)
    }


    //page로 일기 가져오기(만족도 필터링, 검색, 정렬 포함)
    override fun getDiariesPaged(
        sortOrder: SortOrder,
        satisfaction: Satisfaction?,
        searchQuery: String
    ): Flow<PagingData<Diary>> {
        return Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                diaryDao.getDiariesPaged(
                    sortOrder = sortOrder.name,
                    satisfaction = satisfaction?.value,
                    searchQuery = searchQuery
                )
            }
        ).flow.map { pagingData -> pagingData.map { it.asExternalModel() } }
    }


    //랜덤으로 10개 일기 가져오기(만족도 필터링 포함)
    override suspend fun getRandomDiaries(
        satisfaction: Satisfaction?,
    ): List<Diary> {
        val diaries = diaryDao.getRandomDiaryEntities(
            satisfaction = satisfaction?.value
        )

        val dates = diaries.map { it.date }

        if (dates.isEmpty()) return emptyList()

        val cardsByDate = diaryCardDao.getDiaryCardsByDates(dates)
            .groupBy { it.date }

        return diaries.map { diary ->
            diary.asExternalModel().copy(
                diaryCard = cardsByDate[diary.date]
                    .orEmpty()
                    .map { it.asExternalModel() }
            )
        }
    }


    override suspend fun getDiarySatisfactionByDate(date: String): Satisfaction {
        return diaryDao.getDiarySatisfactionByDate(date)
    }

}