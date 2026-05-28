package com.recipe.ai.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gender: String,
    val age: Int,
    val heightCm: Float,
    val weightKg: Float,
    val activityLevel: String,
    val healthGoal: String,
    val healthConditions: String,
    val restrictions: String,
    val tastePreferences: String,
    val preferredCuisines: String
)
