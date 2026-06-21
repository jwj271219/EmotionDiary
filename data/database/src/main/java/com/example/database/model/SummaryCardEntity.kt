package com.example.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.SummaryCard
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "summary_card",
    foreignKeys = [
        ForeignKey(
            entity = DiaryCardEntity::class,
            parentColumns = ["diary_card_id"],
            childColumns = ["summary_card_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("date"),
        Index("emotion_name"),
    ],
)
data class SummaryCardEntity(
    @PrimaryKey
    @ColumnInfo(name = "summary_card_id")
    val summaryCardId: Long,
    val date: String,
    @ColumnInfo(name = "emotion_name")
    val emotionName: String,
    val keywords: String,
    @ColumnInfo(name = "created_time")
    val createdTime: Long,
    val synced: Boolean,
)

fun SummaryCardEntity.asExternalModel() = SummaryCard(
    summaryCardId = summaryCardId,
    date = date,
    emotionName = emotionName,
    keywords = keywords
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() },
    createdTime = createdTime,
    synced = synced,
)

fun SummaryCard.asEntity(synced: Boolean) = SummaryCardEntity(
    summaryCardId = summaryCardId,
    date = date,
    emotionName = emotionName,
    keywords = keywords.joinToString(","),
    createdTime = createdTime,
    synced = synced,
)