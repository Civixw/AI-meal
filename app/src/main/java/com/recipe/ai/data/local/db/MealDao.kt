package com.recipe.ai.data.local.db

import androidx.room.*
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Query("SELECT * FROM meal_records WHERE date = :date ORDER BY mealType")
    fun getMealsByDate(date: String): Flow<List<MealRecordEntity>>

    @Query("SELECT * FROM meal_records WHERE date = :date AND mealType = :mealType")
    suspend fun getMealByDateAndType(date: String, mealType: String): MealRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealRecord(record: MealRecordEntity): Long

    @Update
    suspend fun updateMealRecord(record: MealRecordEntity)

    @Query("SELECT * FROM meal_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date, mealType")
    fun getMealsBetweenDates(startDate: String, endDate: String): Flow<List<MealRecordEntity>>
}
