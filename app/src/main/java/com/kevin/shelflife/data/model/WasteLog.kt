package com.kevin.shelflife.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "waste_log")
data class WasteLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val itemName: String,
    val category: String,
    val quantity: String,
    val wastedDate: Long = System.currentTimeMillis(),
    val estimatedCost: Double = 0.0
)
