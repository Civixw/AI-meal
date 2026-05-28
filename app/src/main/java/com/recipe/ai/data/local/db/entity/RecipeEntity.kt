package com.recipe.ai.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val cookTime: String,
    val difficulty: String,
    val ingredients: String,
    val steps: String,
    val tips: String?,
    val source: String,
    val createdAt: Long,
    val imageUrl: String? = null,
    val imageLocalPath: String? = null,
    val servings: Int = 1,
    val healthLabel: String? = null
)
