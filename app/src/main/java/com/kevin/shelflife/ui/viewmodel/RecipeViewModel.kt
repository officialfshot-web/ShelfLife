package com.kevin.shelflife.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kevin.shelflife.data.api.RecipeApiService
import com.kevin.shelflife.data.model.Recipe
import com.kevin.shelflife.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecipeViewModel : ViewModel() {

    private val repository = RecipeRepository(RecipeApiService.create())

    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _selectedRecipe = MutableStateFlow<Recipe?>(null)
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipe

    fun searchRecipes(ingredient: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val results = repository.findRecipesForIngredient(ingredient)
                _recipes.value = results
                if (results.isEmpty()) {
                    _errorMessage.value = "No recipes found for '$ingredient'. Try a different ingredient."
                }
            } catch (e: Exception) {
                android.util.Log.e("RecipeViewModel", "Search failed", e)
                _errorMessage.value = "Network error. Check your connection and try again."
                _recipes.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getRandomRecipe() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val recipe = repository.getRandomRecipe()
                if (recipe != null) {
                    _recipes.value = listOf(recipe)
                } else {
                    _errorMessage.value = "Could not load a recipe. Please try again."
                }
            } catch (e: Exception) {
                android.util.Log.e("RecipeViewModel", "Random recipe failed", e)
                _errorMessage.value = "Network error. Check your connection and try again."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectRecipe(recipe: Recipe) {
        _selectedRecipe.value = recipe
    }

    fun clearSelection() {
        _selectedRecipe.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
