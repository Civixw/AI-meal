package com.recipe.ai.domain.repository

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.recipe.ai.data.local.db.UserDao
import com.recipe.ai.data.local.db.entity.UserProfileEntity
import com.recipe.ai.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val gson: Gson
) {
    val userProfile: Flow<UserProfile?> = userDao.getUserProfile().map { it?.toDomain() }

    suspend fun saveUserProfile(profile: UserProfile) {
        Log.d("UserRepository", "saveUserProfile called with: $profile")
        val entity = profile.toEntity()
        Log.d("UserRepository", "Entity to save: id=${entity.id}, gender=${entity.gender}, age=${entity.age}")
        try {
            userDao.upsertUserProfile(entity)
            Log.d("UserRepository", "Upsert completed successfully")
        } catch (e: Exception) {
            Log.e("UserRepository", "Upsert failed", e)
            throw e
        }
    }

    private fun UserProfileEntity.toDomain(): UserProfile {
        val listType = object : TypeToken<List<String>>() {}.type
        return UserProfile(
            gender = Gender.valueOf(gender), age = age, heightCm = heightCm, weightKg = weightKg,
            activityLevel = ActivityLevel.valueOf(activityLevel), healthGoal = HealthGoal.valueOf(healthGoal),
            healthConditions = gson.fromJson(healthConditions, listType),
            restrictions = gson.fromJson(restrictions, listType),
            tastePreferences = gson.fromJson(tastePreferences, listType),
            preferredCuisines = gson.fromJson(preferredCuisines, listType)
        )
    }

    private fun UserProfile.toEntity() = UserProfileEntity(
        id = 1, gender = gender.name, age = age, heightCm = heightCm, weightKg = weightKg,
        activityLevel = activityLevel.name, healthGoal = healthGoal.name,
        healthConditions = gson.toJson(healthConditions), restrictions = gson.toJson(restrictions),
        tastePreferences = gson.toJson(tastePreferences), preferredCuisines = gson.toJson(preferredCuisines)
    )
}
