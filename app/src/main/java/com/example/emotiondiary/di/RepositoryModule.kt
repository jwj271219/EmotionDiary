package com.example.emotiondiary.di

import com.example.repository.DiaryRepository
import com.example.repository.DiaryRepositoryImpl
import com.example.repository.EmotionRepository
import com.example.repository.EmotionRepositoryImpl
import com.example.repository.SummaryCardRepository
import com.example.repository.SummaryCardRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindDiaryRepository(
        diaryRepository: DiaryRepositoryImpl
    ): DiaryRepository

    @Binds
    abstract fun bindEmotionRepository(
        emotionRepository: EmotionRepositoryImpl
    ): EmotionRepository

    @Binds
    abstract fun bindSummaryRepository(
        summaryRepository: SummaryCardRepositoryImpl
    ): SummaryCardRepository
}