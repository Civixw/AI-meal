package com.recipe.ai.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import com.recipe.ai.data.local.db.entity.RecipeEntity
import com.recipe.ai.data.local.db.entity.UserProfileEntity

@Database(
    entities = [UserProfileEntity::class, RecipeEntity::class, MealRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun recipeDao(): RecipeDao
    abstract fun mealDao(): MealDao
}
