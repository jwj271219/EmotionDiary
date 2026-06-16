package com.example.database.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import com.example.model.DiaryCard

@Entity(
    tableName = "diary_card",
    foreignKeys = [
        ForeignKey(
            entity = DiaryEntity::class,
            parentColumns = ["date"],
            childColumns = ["date"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("date")]
)
data class DiaryCardEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "diary_card_id")
    val diaryCardId: Long = 0,
    val date: String,
    @ColumnInfo(name = "emotion_name")
    val emotionName: String,
    val content: String?,
    @ColumnInfo(name = "created_time")
    val createdTime: Long,
    @ColumnInfo(name = "updated_time")
    val updatedTime: Long,
    val synced: Boolean,
)

fun DiaryCardEntity.asExternalModel() = DiaryCard(
    diaryCardId = diaryCardId,
    createdTime = createdTime,
    emotionName = emotionName,
    content = content,
    updatedTime = updatedTime,
)

fun DiaryCard.asEntity(date: String, synced: Boolean) = DiaryCardEntity(
    diaryCardId = diaryCardId,
    date = date,
    emotionName = emotionName,
    content = content,
    createdTime = createdTime,
    updatedTime = updatedTime,
    synced = synced,
)