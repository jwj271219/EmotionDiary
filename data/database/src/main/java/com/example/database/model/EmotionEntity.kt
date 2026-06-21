package com.example.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.Emotion
import com.example.model.EmotionCategory

@Entity(
    tableName = "emotion"
)
data class EmotionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "emotion_id")
    val emotionId: Int = 0,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean,
    @ColumnInfo(name = "emotion_name")
    val emotionName: String,
    val image: String?,
    val category: String,
    @ColumnInfo(name = "created_time")
    val createdTime: Long,
    @ColumnInfo(name = "updated_time")
    val updatedTime: Long,
    val synced: Boolean,
)

fun EmotionEntity.asExternalModel() = Emotion(
    emotionId = emotionId,
    isActive = isActive,
    emotionName = emotionName,
    image = image,
    category = EmotionCategory.valueOf(category),
    createdTime = createdTime,
    updatedTime = updatedTime,
)

fun Emotion.asEntity(synced: Boolean) = EmotionEntity(
    emotionId = emotionId,
    isActive = isActive,
    emotionName = emotionName,
    image = image,
    category = category.name,
    createdTime = createdTime,
    updatedTime = updatedTime,
    synced = synced,
)
