package com.example.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import com.example.model.Summary

@Entity(
    tableName = "summary"
)
data class SummaryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "summary_id")
    val summaryId: Int = 0,
    @ColumnInfo(name = "start_date")
    val startDate: String,
    @ColumnInfo(name = "end_date")
    val endDate: String,
    val result: String,
    @ColumnInfo(name = "created_time")
    val createdTime: Long,
    val synced: Boolean,
)

fun SummaryEntity.asExternalModel() = Summary(
    summaryId = summaryId,
    startDate = startDate,
    endDate = endDate,
    result = result,
    createdTime = createdTime,
)

fun Summary.asEntity(synced: Boolean) = SummaryEntity(
    summaryId = summaryId,
    startDate = startDate,
    endDate = endDate,
    result = result,
    createdTime = createdTime,
    synced = synced,
)