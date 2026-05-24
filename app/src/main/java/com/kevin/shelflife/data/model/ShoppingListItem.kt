package com.kevin.shelflife.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_list")
data class ShoppingListItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val quantity: String = "1",
    val isChecked: Boolean = false,
    val addedDate: Long = System.currentTimeMillis()
)
