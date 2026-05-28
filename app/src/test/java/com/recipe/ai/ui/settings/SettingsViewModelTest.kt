package com.recipe.ai.ui.settings

import com.recipe.ai.data.local.datastore.SecurePreferences
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.data.remote.ai.AiConfigManager
import com.recipe.ai.data.remote.ai.VendorPreset
import com.recipe.ai.domain.repository.UserRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var userRepository: UserRepository
    private lateinit var userPreferences: UserPreferences
    private lateinit var aiConfigManager: AiConfigManager
    private lateinit var securePreferences: SecurePreferences
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        userRepository = mockk(relaxed = true)
        userPreferences = mockk(relaxed = true)
        aiConfigManager = mockk(relaxed = true)
        securePreferences = mockk(relaxed = true)

        every { userPreferences.selectedVendorName } returns flowOf("OpenAI")
        every { userPreferences.darkMode } returns flowOf(false)
        every { userPreferences.notificationsEnabled } returns flowOf(true)
        every { userPreferences.displayName } returns flowOf("")
        every { userPreferences.culinaryGoals } returns flowOf("")
        every { securePreferences.apiKey } returns flowOf("")
        every { aiConfigManager.getVendors() } returns VendorPreset.all()
        coEvery { userPreferences.migrateApiKeyIfNeeded(any()) } just runs
        coEvery { userPreferences.migrateVendorIfNeeded() } just runs
        coEvery { userPreferences.setSelectedVendor(any()) } just runs
        every { userRepository.userProfile } returns flowOf(null)

        viewModel = SettingsViewModel(
            userRepository, userPreferences, aiConfigManager, securePreferences
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onVendorSelected updates selected vendor in state`() =
        runTest {
            val vendor = VendorPreset.all().first()
            viewModel.onVendorSelected(vendor)
            testDispatcher.scheduler.advanceUntilIdle()

            val state = viewModel.state.first()
            assertEquals(vendor, state.selectedVendor)
        }

    @Test
    fun `saveApiConfig calls secure preferences and sets vendor`() =
        runTest {
            val vendor = VendorPreset.all().first()
            viewModel.onVendorSelected(vendor)
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.saveApiConfig("sk-test")
            testDispatcher.scheduler.advanceUntilIdle()

            coVerify { securePreferences.saveApiKey("sk-test") }
            coVerify { userPreferences.setSelectedVendor(vendor.name) }
        }

    @Test
    fun `testConnection updates state on success`() =
        runTest {
            coEvery { aiConfigManager.testConnection(any(), any(), any()) } returns Result.success(true)

            viewModel.testConnection()
            testDispatcher.scheduler.advanceUntilIdle()

            val result = viewModel.state.first().connectionTestResult
            assertTrue(result is ConnectionTestResult.Success)
        }

    @Test
    fun `testConnection updates state on failure`() =
        runTest {
            coEvery { aiConfigManager.testConnection(any(), any(), any()) } returns
                Result.failure(Exception("连接失败"))

            viewModel.testConnection()
            testDispatcher.scheduler.advanceUntilIdle()

            val result = viewModel.state.first().connectionTestResult
            assertTrue(result is ConnectionTestResult.Failure)
            assertEquals("连接失败", (result as ConnectionTestResult.Failure).message)
        }
}
