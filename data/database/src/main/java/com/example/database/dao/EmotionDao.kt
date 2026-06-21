package com.example.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.database.model.EmotionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmotionDao {
    @Query("SELECT * FROM emotion WHERE is_active = 1 ORDER BY created_time DESC")
    fun getActiveEmotions(): Flow<List<EmotionEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEmotion(emotion: EmotionEntity)

    @Query("UPDATE emotion SET is_active = 0 WHERE emotion_id = :emotionId")
    suspend fun deActiveEmotion(emotionId: Int)

    @Query("SELECT * FROM emotion WHERE is_active = 0 ORDER BY created_time DESC")
    fun getDeActiveEmotions(): Flow<List<EmotionEntity>>

    @Query("UPDATE emotion SET is_active = 1 WHERE emotion_id = :emotionId")
    suspend fun activeEmotion(emotionId: Int)

    @Query("SELECT * FROM emotion WHERE emotion_name IN (:emotionNames)")
    suspend fun getEmotionsByNames(emotionNames: List<String>): List<EmotionEntity>
}
