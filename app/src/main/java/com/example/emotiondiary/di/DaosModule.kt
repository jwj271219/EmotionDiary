package com.example.emotiondiary.di

import com.example.database.AppDatabase
import com.example.database.dao.DiaryCardDao
import com.example.database.dao.DiaryDao
import com.example.database.dao.EmotionDao
import com.example.database.dao.SummaryCardDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent


@Module
@InstallIn(SingletonComponent::class)
internal object DaoModule {
    @Provides
    fun providesDiaryDao(
        database: AppDatabase,
    ): DiaryDao = database.diaryDao()

    @Provides
    fun providesEmotionDao(
        database: AppDatabase,
    ): EmotionDao = database.emotionDao()

    @Provides
    fun providesDiaryCardDao(
        database: AppDatabase,
    ): DiaryCardDao = database.diaryCardDao()

    @Provides
    fun providesSummaryDao(
        database: AppDatabase,
    ): SummaryCardDao = database.summaryCardDao()
}