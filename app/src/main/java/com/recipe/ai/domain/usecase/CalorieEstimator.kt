package com.recipe.ai.domain.usecase

import com.recipe.ai.domain.model.*
import javax.inject.Inject

class CalorieEstimator @Inject constructor() {

    fun estimateDailyNeed(profile: UserProfile): Int {
        val bmr = if (profile.gender == Gender.FEMALE) {
            (10 * profile.weightKg) + (6.25 * profile.heightCm) - (5 * profile.age) - 161
        } else {
            (10 * profile.weightKg) + (6.25 * profile.heightCm) - (5 * profile.age) + 5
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
