package com.example.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.example.database.model.SummaryCardEntity
import androidx.room.Query

@Dao
interface SummaryCardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSummaryCards(summaryCards: List<SummaryCardEntity>)

    @Query("""
    SELECT * FROM summary_card
    WHERE date BETWEEN :startDate AND :endDate
    ORDER BY date ASC, emotion_name ASC
""")
    suspend fun getSummaryCardByDateRange(
        startDate: String,
        endDate: String,
    ): List<SummaryCardEntity>
}