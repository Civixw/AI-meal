package com.recipe.ai.domain.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.recipe.ai.data.local.db.RecipeDao
import com.recipe.ai.data.local.db.entity.RecipeEntity
import com.recipe.ai.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val recipeDao: RecipeDao,
    private val gson: Gson
) {
    suspend fun getRecipeById(id: Long): Recipe? = recipeDao.getRecipeById(id)?.toDomain()

    suspend fun saveRecipe(recipe: Recipe): Long = recipeDao.insertRecipe(recipe.toEntity())

    suspend fun saveRecipes(recipes: List<Recipe>): List<Long> = recipeDao.insertRecipes(recipes.map { it.toEntity() })

    fun getAllRecipes(): Flow<List<Recipe>> = recipeDao.getAllRecipes().map { list -> list.map { it.toDomain() } }

    suspend fun updateRecipeImage(recipeId: Long, imageUrl: String?, imageLocalPath: String?) {
        recipeDao.updateRecipeImage(recipeId, imageUrl, imageLocalPath)
    }

    suspend fun getRecentRecipeNames(since: Long, limit: Int = 20): List<String> =
        recipeDao.getRecentRecipeNames(since, limit)

    private fun RecipeEntity.toDomain(): Recipe {
        val ingredientType = object : TypeToken<List<Ingredient>>() {}.type
        val stepType = object : TypeToken<List<String>>() {}.type
        return Recipe(id = id, name = name, calories = calories, protein = protein, carbs = carbs, fat = fat,
            cookTime = cookTime, difficulty = RecipeDifficulty.valueOf(difficulty),
            ingredients = gson.fromJson(ingredients, ingredientType), steps = gson.fromJson(steps, stepType),
            tips = tips, source = source, imageUrl = imageUrl, imageLocalPath = imageLocalPath,
            servings = servings, healthLabel = healthLabel)
    }

    private fun Recipe.toEntity() = RecipeEntity(id = id, name = name, calories = calories, protein = protein,
        carbs = carbs, fat = fat, cookTime = cookTime, difficulty = difficulty.name,
        ingredients = gson.toJson(ingredients), steps = gson.toJson(steps), tips = tips, source = source,
        createdAt = System.currentTimeMillis(), imageUrl = imageUrl, imageLocalPath = imageLocalPath,
        servings = servings, healthLabel = healthLabel)
}
