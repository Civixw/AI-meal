package com.recipe.ai.domain.model

enum class Gender { MALE, FEMALE, OTHER }

enum class ActivityLevel(val multiplier: Double) {
    SEDENTARY(1.2),
    LIGHTLY_ACTIVE(1.375),
    MODERATELY_ACTIVE(1.55),
    VERY_ACTIVE(1.725)
}

enum class HealthGoal { LOSE_FAT, BUILD_MUSCLE, MAINTAIN, EAT_HEALTHIER }

enum class MealType { BREAKFAST, LUNCH, DINNER }

enum class RecipeDifficulty { EASY, MEDIUM, HARD }
