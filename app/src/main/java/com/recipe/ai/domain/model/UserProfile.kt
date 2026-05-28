package com.recipe.ai.domain.model

data class UserProfile(
    val gender: Gender = Gender.MALE,
    val age: Int = 25,
    val heightCm: Float = 170f,
    val weightKg: Float = 65f,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val healthGoal: HealthGoal = HealthGoal.MAINTAIN,
    val healthConditions: List<String> = emptyList(),
    val restrictions: List<String> = emptyList(),
    val tastePreferences: List<String> = emptyList(),
    val preferredCuisines: List<String> = emptyList()
) {
    val bmi: Float
        get() {
            val heightM = heightCm / 100f
            return weightKg / (heightM * heightM)
        }
}
