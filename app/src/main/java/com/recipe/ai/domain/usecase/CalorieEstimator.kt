package com.recipe.ai.domain.usecase

import com.recipe.ai.domain.model.*
import javax.inject.Inject

class CalorieEstimator @Inject constructor() {

    fun estimateDailyNeed(profile: UserProfile): Int {
        val bmr = if (profile.gender == Gender.FEMALE) {
            447.593 + (9.247 * profile.weightKg) + (3.098 * profile.heightCm) - (4.330 * profile.age)
        } else {
            88.362 + (13.397 * profile.weightKg) + (4.799 * profile.heightCm) - (5.677 * profile.age)
        }
        val tdee = bmr * profile.activityLevel.multiplier
        return when (profile.healthGoal) {
            HealthGoal.LOSE_FAT -> (tdee * 0.8).toInt()
            HealthGoal.BUILD_MUSCLE -> (tdee * 1.1).toInt()
            HealthGoal.MAINTAIN, HealthGoal.EAT_HEALTHIER -> tdee.toInt()
        }
    }

    fun estimateRemaining(eaten: Int, dailyNeed: Int): Int = maxOf(0, dailyNeed - eaten)
}
