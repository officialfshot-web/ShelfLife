package com.kevin.shelflife.data.repository

import com.kevin.shelflife.data.api.RecipeApiService
import com.kevin.shelflife.data.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RecipeRepository(private val apiService: RecipeApiService) {

    suspend fun findRecipesForIngredient(ingredient: String): List<Recipe> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.searchByIngredient(ingredient)
            response.meals?.map { meal ->
                // Fetch full details for each recipe
                val details = apiService.getRecipeDetails(meal.idMeal)
                val fullMeal = details.meals?.firstOrNull()
                Recipe(
                    id = meal.idMeal,
                    name = meal.strMeal,
                    imageUrl = meal.strMealThumb,
                    category = fullMeal?.strCategory ?: meal.strCategory ?: "Unknown",
                    instructions = fullMeal?.strInstructions ?: "",
                    ingredients = fullMeal?.toIngredientsList() ?: emptyList(),
                    sourceUrl = fullMeal?.strSource ?: ""
                )
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getRandomRecipe(): Recipe? = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getRandomRecipe()
            val meal = response.meals?.firstOrNull()
            meal?.let {
                Recipe(
                    id = it.idMeal,
                    name = it.strMeal,
                    imageUrl = it.strMealThumb,
                    category = it.strCategory ?: "Unknown",
                    instructions = it.strInstructions ?: "",
                    ingredients = it.toIngredientsList(),
                    sourceUrl = it.strSource ?: ""
                )
            }
        } catch (e: Exception) {
            null
        }
    }
}
