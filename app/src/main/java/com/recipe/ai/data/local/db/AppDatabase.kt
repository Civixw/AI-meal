package com.recipe.ai.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import com.recipe.ai.data.local.db.entity.RecipeEntity
import com.recipe.ai.data.local.db.entity.UserProfileEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE recipes ADD COLUMN imageUrl TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE recipes ADD COLUMN imageLocalPath TEXT DEFAULT NULL")
    }
}

@Database(
    entities = [UserProfileEntity::class, RecipeEntity::class, MealRecordEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun recipeDao(): RecipeDao
    abstract fun mealDao(): MealDao
}
