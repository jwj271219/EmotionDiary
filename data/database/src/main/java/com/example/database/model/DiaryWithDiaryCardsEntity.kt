package com.example.database.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.model.Diary

data class DiaryWithDiaryCardsEntity(
    @Embedded val diary: DiaryEntity,
    @Relation(
        parentColumn = "date",
        entityColumn = "date"
    )
    val diaryCards: List<DiaryCardEntity>
)

fun DiaryWithDiaryCardsEntity.asExternalModel() = Diary(
    date = diary.date,
    satisfaction = diary.satisfaction,
    diaryCard = diaryCards.map{it.asExternalModel()},
    updatedTime = diary.updatedTime
)