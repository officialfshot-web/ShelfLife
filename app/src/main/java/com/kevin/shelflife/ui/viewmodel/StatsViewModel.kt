package com.kevin.shelflife.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kevin.shelflife.data.local.ShelfLifeDatabase
import com.kevin.shelflife.data.repository.PantryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class StatsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ShelfLifeDatabase.getDatabase(application)
    private val repository = PantryRepository(
        db.pantryItemDao(),
        db.shoppingListDao(),
        db.wasteLogDao(),
        application
    )

    val wasteLogs = repository.wasteLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalWasteValue = repository.totalWasteValue
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val wasteCount = repository.wasteCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val wasteByCategory = repository.wasteByCategory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
