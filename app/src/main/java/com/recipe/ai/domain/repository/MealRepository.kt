package com.recipe.ai.domain.repository

import com.recipe.ai.data.local.db.MealDao
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import com.recipe.ai.domain.model.MealRecord
import com.recipe.ai.domain.model.MealType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepository @Inject constructor(private val mealDao: MealDao) {
    fun getMealsByDate(date: String): Flow<List<MealRecord>> =
        mealDao.getMealsByDate(date).map { list -> list.map { it.toDomain() } }

    suspend fun getMealByDateAndType(date: String, mealType: MealType): MealRecord? =
        mealDao.getMealByDateAndType(date, mealType.name)?.toDomain()

    suspend fun saveMealRecord(record: MealRecord): Long = mealDao.insertMealRecord(record.toEntity())

    suspend fun updateMealRecord(record: MealRecord) = mealDao.updateMealRecord(record.toEntity())

    private fun MealRecordEntity.toDomain() = MealRecord(id = id, date = date, mealType = MealType.valueOf(mealType),
        recipeId = recipeId, isCompleted = isCompleted, completedAt = completedAt)

    private fun MealRecord.toEntity() = MealRecordEntity(id = id, date = date, mealType = mealType.name,
        recipeId = recipeId, isCompleted = isCompleted, completedAt = completedAt)
}
