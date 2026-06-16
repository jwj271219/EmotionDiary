package com.example.repository

import jakarta.inject.Inject
import com.example.database.dao.EmotionDao
import com.example.database.model.asEntity
import com.example.database.model.asExternalModel
import com.example.model.Emotion
import com.example.model.EmotionCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


interface EmotionRepository{
    fun getActiveEmotions(): Flow<List<Emotion>>
    suspend fun addEmotion(name: String, category: EmotionCategory)
    suspend fun deActiveEmotion(emotionId: Int)

}

class EmotionRepositoryImpl @Inject constructor(
    private val emotionDao: EmotionDao
): EmotionRepository {


    //isActive가 true인 감정 조회
    override fun getActiveEmotions(): Flow<List<Emotion>> {
        return emotionDao.getActiveEmotions().map { list ->
            list.map { entity -> entity.asExternalModel() } }
    }


    //감정 추가
    override suspend fun addEmotion(name: String, category: EmotionCategory) {
        emotionDao.insertEmotion(
            Emotion(
                emotionId = 0,
                emotionName = name,
                category = category,
                isActive = true,
                image = null,
                createdTime = System.currentTimeMillis(),
                updatedTime = System.currentTimeMillis(),
            ).asEntity(synced = false)
        )
    }


    //감정 데이터의 is_active = 0으로 변경
    override suspend fun deActiveEmotion(emotionId: Int) {
        emotionDao.deActiveEmotion(emotionId)
    }
}