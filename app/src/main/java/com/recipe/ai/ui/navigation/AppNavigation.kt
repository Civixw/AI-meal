package com.recipe.ai.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.ui.onboarding.*
import com.recipe.ai.ui.home.HomeScreen
import com.recipe.ai.ui.recommendation.RecommendationScreen
import com.recipe.ai.ui.detail.RecipeDetailScreen
import com.recipe.ai.ui.settings.SettingsScreen
import com.recipe.ai.domain.model.MealType
import java.time.LocalTime

object Routes {
    const val ONBOARDING_BASIC = "onboarding_basic"
    const val ONBOARDING_ACTIVITY = "onboarding_activity"
    const val ONBOARDING_GOAL = "onboarding_goal"
    const val ONBOARDING_CONDITIONS = "onboarding_conditions"
    const val ONBOARDING_TASTE = "onboarding_taste"
    const val HOME = "home"
    const val CAMERA = "camera"
    const val RECOMMENDATION = "recommendation"
    const val RECOMMENDATION_WITH_MEAL = "recommendation/{mealType}"
    const val RECIPE_DETAIL = "recipe_detail/{recipeId}/{mealType}"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation(userPreferences: UserPreferences) {
    val navController = rememberNavController()
    val onboardingCompleted by userPreferences.onboardingCompleted.collectAsState(initial = null)

    // 如果还在加载中，显示空白页
    if (onboardingCompleted == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = remember(onboardingCompleted) {
        if (onboardingCompleted == true) Routes.HOME else Routes.ONBOARDING_BASIC
    }

    // 共享的 ViewModel，所有引导页使用同一个实例
    val onboardingViewModel: OnboardingViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = startDestination) {
        // 引导页路由，所有页面共享同一个 ViewModel
        composable(Routes.ONBOARDING_BASIC) {
            BasicInfoScreen(
                viewModel = onboardingViewModel,
                onNext = { navController.navigate(Routes.ONBOARDING_ACTIVITY) },
                onSkip = { navController.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } } }
            )
        }
        composable(Routes.ONBOARDING_ACTIVITY) {
            ActivityLevelScreen(
                viewModel = onboardingViewModel,
                onNext = { navController.navigate(Routes.ONBOARDING_GOAL) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ONBOARDING_GOAL) {
            HealthGoalScreen(
                viewModel = onboardingViewModel,
                onNext = { navController.navigate(Routes.ONBOARDING_CONDITIONS) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ONBOARDING_CONDITIONS) {
            HealthConditionsScreen(
                viewModel = onboardingViewModel,
                onNext = { navController.navigate(Routes.ONBOARDING_TASTE) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ONBOARDING_TASTE) {
            TastePreferencesScreen(
                viewModel = onboardingViewModel,
                onComplete = { navController.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } } },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onCameraClick = { navController.navigate(Routes.CAMERA) },
                onRecommendClick = {
                    val hour = LocalTime.now().hour
                    val mealType = when {
                        hour < 10 -> MealType.BREAKFAST
                        hour < 14 -> MealType.LUNCH
                        else -> MealType.DINNER
                    }
                    navController.navigate("recommendation/${mealType.name}")
                },
                onRecipeClick = { id, mealType -> navController.navigate("recipe_detail/$id/${mealType.name}") },
                onHistoryClick = { navController.navigate(Routes.HISTORY) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(
            route = Routes.RECOMMENDATION_WITH_MEAL,
            arguments = listOf(navArgument("mealType") { type = NavType.StringType })
        ) { backStackEntry ->
            val mealTypeString = backStackEntry.arguments?.getString("mealType") ?: "LUNCH"
            val mealType = try { MealType.valueOf(mealTypeString) } catch (e: Exception) { MealType.LUNCH }

            RecommendationScreen(
                mealType = mealType,
                onRecipeClick = { id, mealType -> navController.navigate("recipe_detail/$id/${mealType.name}") },
                onBack = { navController.popBackStack() }
            )
        }
        // 兼容旧路由（无餐次参数）
        composable(Routes.RECOMMENDATION) {
            RecommendationScreen(
                mealType = MealType.LUNCH,
                onRecipeClick = { id, mealType -> navController.navigate("recipe_detail/$id/${mealType.name}") },
                onBack = { navController.popBackStack() }
            )
        }
        // Placeholder routes for screens not yet implemented
        composable(Routes.CAMERA) { Text("拍照识食材 - 开发中") }
        composable(
            route = Routes.RECIPE_DETAIL,
            arguments = listOf(
                navArgument("recipeId") { type = NavType.LongType },
                navArgument("mealType") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getLong("recipeId") ?: return@composable
            val mealTypeString = backStackEntry.arguments?.getString("mealType") ?: "LUNCH"
            val mealType = try { MealType.valueOf(mealTypeString) } catch (e: Exception) { MealType.LUNCH }

            RecipeDetailScreen(
                recipeId = recipeId,
                mealType = mealType,
                onBack = { navController.popBackStack() },
                onNavigateHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HISTORY) { Text("历史记录 - 开发中") }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
