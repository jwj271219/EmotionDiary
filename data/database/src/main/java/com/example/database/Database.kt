package com.example.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.database.dao.DiaryCardDao
import com.example.database.dao.DiaryDao
import com.example.database.dao.EmotionDao
import com.example.database.dao.SummaryDao
import com.example.database.model.DiaryCardEntity
import com.example.database.model.DiaryEntity
import com.example.database.model.EmotionEntity
import com.example.database.model.SummaryEntity
import com.example.database.util.SatisfactionConverter


@Database(
    entities = [
        DiaryCardEntity::class,
        DiaryEntity::class,
        EmotionEntity::class,
        SummaryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    SatisfactionConverter::class
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun diaryCardDao(): DiaryCardDao
    abstract fun diaryDao(): DiaryDao
    abstract fun emotionDao(): EmotionDao
    abstract fun summaryDao(): SummaryDao
}