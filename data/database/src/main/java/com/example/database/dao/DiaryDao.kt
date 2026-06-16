package com.example.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.database.model.DiaryEntity
import kotlinx.coroutines.flow.Flow
import androidx.room.Update
import com.example.model.Diary
import androidx.paging.PagingSource
import androidx.room.Transaction
import com.example.database.model.DiaryWithDiaryCardsEntity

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
}