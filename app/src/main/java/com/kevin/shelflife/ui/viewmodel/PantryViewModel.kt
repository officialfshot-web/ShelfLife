package com.kevin.shelflife.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kevin.shelflife.data.local.ShelfLifeDatabase
import com.kevin.shelflife.data.model.PantryItem
import com.kevin.shelflife.data.model.ShoppingListItem
import com.kevin.shelflife.data.repository.PantryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PantryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ShelfLifeDatabase.getDatabase(application)
    private val repository = PantryRepository(
        db.pantryItemDao(),
        db.shoppingListDao(),
        db.wasteLogDao(),
        application
    )

    val activeItems: StateFlow<List<PantryItem>> = repository.activeItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consumedItems: StateFlow<List<PantryItem>> = repository.consumedItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shoppingList: StateFlow<List<ShoppingListItem>> = repository.shoppingList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalWasteValue = repository.totalWasteValue
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val wasteCount = repository.wasteCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun addItem(item: PantryItem) = safeCall { repository.addItem(item) }
    fun updateItem(item: PantryItem) = safeCall { repository.updateItem(item) }
    fun deleteItem(item: PantryItem) = safeCall { repository.deleteItem(item) }
    fun markAsConsumed(item: PantryItem) = safeCall { repository.markAsConsumed(item) }
    fun addToShoppingList(name: String, quantity: String = "1") = safeCall { repository.addToShoppingList(name, quantity) }
    fun toggleShoppingItem(item: ShoppingListItem) = safeCall { repository.toggleShoppingItem(item) }
    fun deleteShoppingItem(item: ShoppingListItem) = safeCall { repository.deleteShoppingItem(item) }
    fun clearCheckedShoppingItems() = safeCall { repository.clearCheckedShoppingItems() }

    private fun safeCall(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
                _errorMessage.value = null
            } catch (e: Exception) {
                android.util.Log.e("PantryViewModel", "Operation failed", e)
                _errorMessage.value = "Something went wrong. Please try again."
            }
        }
    }
}
