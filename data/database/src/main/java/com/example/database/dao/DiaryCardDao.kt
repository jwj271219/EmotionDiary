package com.example.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.database.model.DiaryCardEntity


@Dao
interface DiaryCardDao {
    @Query("SELECT * FROM diary_card WHERE date = :date ORDER BY created_time ASC")
    suspend fun getDiaryCardsByDate(date: String): List<DiaryCardEntity>

    @Update
    suspend fun updateDiaryCards(diaryCards: List<DiaryCardEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiaryCard(diaryCard: DiaryCardEntity): Long

    @Query("DELETE FROM diary_card WHERE diary_card_id = :cardId")
    suspend fun deleteDiaryCard(cardId: Long)


}