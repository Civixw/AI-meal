package com.recipe.ai.data.remote.ai

import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AiConfigManagerTest {

    private lateinit var server: MockWebServer
    private lateinit var manager: AiConfigManager

    @Before
    fun setup() {
        server = MockWebServer()
        val client = OkHttpClient.Builder().build()
        manager = AiConfigManager(client)
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    @Test
    fun `testConnection returns success on 200`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{}"""))
        server.start()

        val result = manager.testConnection(
            server.url("/").toString().trimEnd('/'), "test-key", "test-model"
        )
        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrDefault(false))
    }

    @Test
    fun `testConnection returns failure on 401`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401))
        server.start()

        val result = manager.testConnection(
            server.url("/").toString().trimEnd('/'), "bad-key", "test-model"
        )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("API Key 无效") == true)
    }

    @Test
    fun `getVendors returns 3 items`() {
        val vendors = manager.getVendors()
        assertEquals(3, vendors.size)
    }
}
