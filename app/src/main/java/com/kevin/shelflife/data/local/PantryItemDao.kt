package com.kevin.shelflife.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.kevin.shelflife.data.model.PantryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryItemDao {

    @Query("SELECT * FROM pantry_items WHERE isConsumed = 0 ORDER BY expiryDate ASC")
    fun getAllActiveItems(): Flow<List<PantryItem>>

    @Query("SELECT * FROM pantry_items WHERE isConsumed = 1 ORDER BY expiryDate DESC")
    fun getConsumedItems(): Flow<List<PantryItem>>

    @Query("SELECT * FROM pantry_items WHERE isConsumed = 0 AND expiryDate <= :deadline ORDER BY expiryDate ASC")
    suspend fun getItemsExpiringBefore(deadline: Long): List<PantryItem>

    @Query("SELECT * FROM pantry_items WHERE id = :id")
    suspend fun getItemById(id: Int): PantryItem?

    @Insert
    suspend fun insert(item: PantryItem): Long

    @Update
    suspend fun update(item: PantryItem)

    @Delete
    suspend fun delete(item: PantryItem)

    @Query("SELECT COUNT(*) FROM pantry_items WHERE isConsumed = 0")
    fun getActiveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM pantry_items WHERE isConsumed = 0 AND expiryDate < :now")
    fun getExpiredCount(now: Long): Flow<Int>

    @Query("SELECT category, COUNT(*) as count FROM pantry_items WHERE isConsumed = 0 GROUP BY category")
    fun getCategoryCounts(): Flow<List<CategoryCount>>

    @Query("UPDATE pantry_items SET isExpired = 1 WHERE expiryDate < :now AND isConsumed = 0")
    suspend fun markExpiredItems(now: Long)
}

data class CategoryCount(
    val category: String,
    val count: Int
)
