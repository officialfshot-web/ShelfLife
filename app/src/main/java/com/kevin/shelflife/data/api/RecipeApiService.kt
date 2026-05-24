package com.kevin.shelflife.data.api

import com.kevin.shelflife.data.model.Recipe
import com.kevin.shelflife.data.model.RecipeResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface RecipeApiService {

    @GET("api/json/v1/1/filter.php")
    suspend fun searchByIngredient(@Query("i") ingredient: String): RecipeResponse

    @GET("api/json/v1/1/lookup.php")
    suspend fun getRecipeDetails(@Query("i") id: String): RecipeResponse

    @GET("api/json/v1/1/random.php")
    suspend fun getRandomRecipe(): RecipeResponse

    companion object {
        private const val BASE_URL = "https://www.themealdb.com/"

        fun create(): RecipeApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(RecipeApiService::class.java)
        }
    }
}
