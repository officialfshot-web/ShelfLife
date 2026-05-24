package com.kevin.shelflife.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kevin.shelflife.data.model.WasteLog
import kotlinx.coroutines.flow.Flow

@Dao
interface WasteLogDao {

    @Insert
    suspend fun insert(log: WasteLog)

    @Query("SELECT * FROM waste_log ORDER BY wastedDate DESC")
    fun getAllLogs(): Flow<List<WasteLog>>

    @Query("SELECT SUM(estimatedCost) FROM waste_log")
    fun getTotalWasteValue(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM waste_log")
    fun getWasteCount(): Flow<Int>

    @Query("SELECT category, COUNT(*) as count, SUM(estimatedCost) as total FROM waste_log GROUP BY category")
    fun getWasteByCategory(): Flow<List<WasteCategorySummary>>

    @Query("SELECT COUNT(*) FROM waste_log WHERE wastedDate >= :startOfMonth")
    fun getMonthlyWasteCount(startOfMonth: Long): Flow<Int>
}

data class WasteCategorySummary(
    val category: String,
    val count: Int,
    val total: Double
)
