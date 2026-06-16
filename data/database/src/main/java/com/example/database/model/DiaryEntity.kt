package com.example.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.Diary
import com.example.model.Satisfaction

@Entity(
    tableName = "diary"
)
data class DiaryEntity(
    @PrimaryKey
    val date: String,
    val satisfaction: Satisfaction,
    @ColumnInfo(name = "updated_time")
    val updatedTime: Long,
    val synced: Boolean,
)

fun DiaryEntity.asExternalModel() = Diary(
    date = date,
    satisfaction = satisfaction,
    updatedTime = updatedTime,
)

fun Diary.asEntity(synced: Boolean) = DiaryEntity(
    date = date,
    satisfaction = satisfaction,
    updatedTime = updatedTime,
    synced = synced,
)