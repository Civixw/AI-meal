package com.recipe.ai.data.local.db

import androidx.room.*
import com.recipe.ai.data.local.db.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipeById(id: Long): RecipeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>): List<Long>

    @Query("SELECT * FROM recipes ORDER BY createdAt DESC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT name FROM recipes WHERE createdAt > :since ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentRecipeNames(since: Long, limit: Int = 20): List<String>

    @Query("UPDATE recipes SET imageUrl = :imageUrl, imageLocalPath = :imageLocalPath WHERE id = :recipeId")
    suspend fun updateRecipeImage(recipeId: Long, imageUrl: String?, imageLocalPath: String?)
}
