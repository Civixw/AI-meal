package com.recipe.ai.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val API_KEY = stringPreferencesKey("api_key")
        val SELECTED_VENDOR = stringPreferencesKey("selected_vendor")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val CULINARY_GOALS = stringPreferencesKey("culinary_goals")
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { it[ONBOARDING_COMPLETED] ?: false }

    val selectedVendorName: Flow<String> = context.dataStore.data
        .map { it[SELECTED_VENDOR] ?: "OpenAI" }

    val darkMode: Flow<Boolean> = context.dataStore.data
        .map { it[DARK_MODE] ?: false }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[NOTIFICATIONS_ENABLED] ?: true }

    val displayName: Flow<String> = context.dataStore.data
        .map { it[DISPLAY_NAME] ?: "" }

    val culinaryGoals: Flow<String> = context.dataStore.data
        .map { it[CULINARY_GOALS] ?: "" }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setSelectedVendor(name: String) {
        context.dataStore.edit { it[SELECTED_VENDOR] = name }
    }

    suspend fun migrateVendorIfNeeded() {
        val oldBaseUrl = context.dataStore.data.map {
            it[stringPreferencesKey("api_base_url")] ?: ""
        }.first()
        if (oldBaseUrl.isNotBlank()) {
            val vendorName = when {
                oldBaseUrl.contains("dashscope") -> "阿里云 (DashScope)"
                oldBaseUrl.contains("bigmodel") -> "智谱 GLM"
                else -> "OpenAI"
            }
            val currentVendor = context.dataStore.data.map {
                it[SELECTED_VENDOR]
            }.first()
            if (currentVendor == null) {
                context.dataStore.edit { it[SELECTED_VENDOR] = vendorName }
            }
        }
    }

    suspend fun migrateApiKeyIfNeeded(securePreferences: SecurePreferences) {
        val oldKey = context.dataStore.data.map { it[API_KEY] ?: "" }.first()
        if (oldKey.isNotEmpty() && securePreferences.getApiKeySync().isEmpty()) {
            securePreferences.saveApiKey(oldKey)
            context.dataStore.edit { it.remove(API_KEY) }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { it[DISPLAY_NAME] = name }
    }

    suspend fun setCulinaryGoals(goals: String) {
        context.dataStore.edit { it[CULINARY_GOALS] = goals }
    }
}
