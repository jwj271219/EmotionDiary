package com.example.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.database.model.DiaryEntity
import com.example.database.model.DiaryWithDiaryCardsEntity
import com.example.model.Satisfaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary WHERE date BETWEEN :startDate AND :endDate")
    fun getDiaryByDateRange(startDate: String, endDate: String): Flow<List<DiaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiary(diary: DiaryEntity)

    @Update
    suspend fun updateDiary(diary: DiaryEntity)

    @Transaction
    @Query("""
        SELECT * FROM diary
        WHERE (:satisfaction IS NULL OR satisfaction = :satisfaction)
          AND (
              :searchQuery = ''
              OR date LIKE '%' || :searchQuery || '%'
              OR EXISTS (
                  SELECT 1
                  FROM diary_card
                  WHERE diary_card.date = diary.date
                    AND (
                        diary_card.content LIKE '%' || :searchQuery || '%'
                        OR diary_card.emotion_name LIKE '%' || :searchQuery || '%'
                    )
              )
          )
        ORDER BY
          CASE WHEN :sortOrder = 'LATEST' THEN date END DESC,
          CASE WHEN :sortOrder = 'OLDEST' THEN date END ASC
    """)
    fun getDiariesPaged(
        sortOrder: String,
        satisfaction: Int?,
        searchQuery: String,
    ): PagingSource<Int, DiaryWithDiaryCardsEntity>

    @Transaction
    @Query("""
        SELECT * FROM diary
        WHERE (:satisfaction IS NULL OR satisfaction = :satisfaction)
        ORDER BY RANDOM()
        LIMIT 10
    """)
    suspend fun getRandomDiaries(
        satisfaction: Int?,
    ): List<DiaryWithDiaryCardsEntity>


    @Query("SELECT satisfaction FROM diary WHERE date = :date")
    suspend fun getDiarySatisfactionByDate(date: String): Satisfaction
}