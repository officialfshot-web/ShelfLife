package com.kevin.shelflife.data.repository

import android.content.Context
import com.kevin.shelflife.data.local.PantryItemDao
import com.kevin.shelflife.data.local.ShoppingListDao
import com.kevin.shelflife.data.local.WasteLogDao
import com.kevin.shelflife.data.model.PantryItem
import com.kevin.shelflife.data.model.ShoppingListItem
import com.kevin.shelflife.data.model.WasteLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PantryRepository(
    private val pantryDao: PantryItemDao,
    private val shoppingDao: ShoppingListDao,
    private val wasteDao: WasteLogDao,
    private val context: Context
) {

    val activeItems: Flow<List<PantryItem>> = pantryDao.getAllActiveItems()
    val consumedItems: Flow<List<PantryItem>> = pantryDao.getConsumedItems()
    val shoppingList: Flow<List<ShoppingListItem>> = shoppingDao.getAllItems()
    val wasteLogs: Flow<List<WasteLog>> = wasteDao.getAllLogs()
    val totalWasteValue: Flow<Double?> = wasteDao.getTotalWasteValue()
    val wasteCount: Flow<Int> = wasteDao.getWasteCount()
    val wasteByCategory: Flow<List<com.kevin.shelflife.data.local.WasteCategorySummary>> = wasteDao.getWasteByCategory()

    suspend fun addItem(item: PantryItem) = pantryDao.insert(item)

    suspend fun updateItem(item: PantryItem) = pantryDao.update(item)

    suspend fun deleteItem(item: PantryItem) {
        // Log waste if item is being deleted before consumption
        if (!item.isConsumed) {
            wasteDao.insert(
                WasteLog(
                    itemName = item.name,
                    category = item.category,
                    quantity = item.quantity,
                    estimatedCost = estimateCost(item.category)
                )
            )
        }
        pantryDao.delete(item)
    }

    suspend fun markAsConsumed(item: PantryItem) {
        pantryDao.update(item.copy(isConsumed = true))
    }

    suspend fun addToShoppingList(name: String, quantity: String = "1") {
        shoppingDao.insert(ShoppingListItem(name = name, quantity = quantity))
    }

    suspend fun toggleShoppingItem(item: ShoppingListItem) {
        shoppingDao.update(item.copy(isChecked = !item.isChecked))
    }

    suspend fun deleteShoppingItem(item: ShoppingListItem) = shoppingDao.delete(item)

    suspend fun clearCheckedShoppingItems() = shoppingDao.deleteCheckedItems()

    suspend fun getItemsExpiringSoon(): List<PantryItem> {
        val threeDaysLater = System.currentTimeMillis() + (3 * 24 * 60 * 60 * 1000)
        return pantryDao.getItemsExpiringBefore(threeDaysLater)
    }

    suspend fun markExpiredItems() = pantryDao.markExpiredItems(System.currentTimeMillis())

    private fun estimateCost(category: String): Double {
        return when (category) {
            "Dairy" -> 4.0
            "Meat" -> 8.0
            "Produce" -> 3.0
            "Bakery" -> 5.0
            "Frozen" -> 6.0
            "Beverages" -> 2.5
            else -> 3.5
        }
    }
}
