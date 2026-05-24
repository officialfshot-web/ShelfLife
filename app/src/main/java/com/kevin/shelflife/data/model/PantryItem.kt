package com.kevin.shelflife.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pantry_items")
data class PantryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String = "Other",
    val expiryDate: Long,
    val addedDate: Long = System.currentTimeMillis(),
    val quantity: String = "1",
    val imageUri: String? = null,
    val isConsumed: Boolean = false,
    val isExpired: Boolean = false
) {
    fun daysUntilExpiry(): Int {
        val diff = expiryDate - System.currentTimeMillis()
        return (diff / (1000 * 60 * 60 * 24)).toInt()
    }

    fun isExpiringSoon(): Boolean {
        val days = daysUntilExpiry()
        return days in 0..3 && !isConsumed
    }

    fun isDanger(): Boolean {
        val days = daysUntilExpiry()
        return days < 0 && !isConsumed
    }
}
