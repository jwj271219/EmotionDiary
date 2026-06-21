package com.example.repository

import com.example.database.dao.EmotionDao
import com.example.database.model.asEntity
import com.example.database.model.asExternalModel
import com.example.model.Emotion
import com.example.model.EmotionCategory
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


interface EmotionRepository{
    fun getActiveEmotions(): Flow<List<Emotion>>
    suspend fun addEmotion(name: String, category: EmotionCategory, image: String?)
    suspend fun deActiveEmotion(emotionId: Int)
    fun getDeActiveEmotions(): Flow<List<Emotion>>
    suspend fun activeEmotion(emotionId: Int)
    suspend fun getEmotionsByNames(emotionNames: List<String>): List<Emotion>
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
    override suspend fun addEmotion(name: String, category: EmotionCategory, image: String?) {
        emotionDao.insertEmotion(
            Emotion(
                emotionId = 0,
                emotionName = name,
                category = category,
                isActive = true,
                image = image,
                createdTime = System.currentTimeMillis(),
                updatedTime = System.currentTimeMillis(),
            ).asEntity(synced = false)
        )
    }


    //감정 데이터의 is_active = 0으로 변경
    override suspend fun deActiveEmotion(emotionId: Int) {
        emotionDao.deActiveEmotion(emotionId)
    }

    override fun getDeActiveEmotions(): Flow<List<Emotion>> {
        return emotionDao.getDeActiveEmotions().map { list ->
            list.map { entity -> entity.asExternalModel() }
        }
    }

    override suspend fun activeEmotion(emotionId: Int) {
        emotionDao.activeEmotion(emotionId)
    }

    override suspend fun getEmotionsByNames(emotionNames: List<String>): List<Emotion> {
        return emotionDao.getEmotionsByNames(emotionNames).map { it.asExternalModel() }
    }
}