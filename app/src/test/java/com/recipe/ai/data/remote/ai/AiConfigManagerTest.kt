package com.recipe.ai.data.remote.ai

import com.google.gson.Gson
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
        manager = AiConfigManager(client, Gson())
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    @Test
    fun `fetchModels returns model list on successful response`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"data":[{"id":"model-a"},{"id":"model-b"}]}""")
        )
        server.start()

        val result = manager.fetchModels(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isSuccess)
        assertEquals(listOf("model-a", "model-b"), result.getOrDefault(emptyList()))
    }

    @Test
    fun `fetchModels returns failure on 401`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401))
        server.start()

        val result = manager.fetchModels(server.url("/").toString().trimEnd('/'), "bad-key")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("API Key 无效") == true)
    }

    @Test
    fun `fetchModels returns failure on 404`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(404))
        server.start()

        val result = manager.fetchModels(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("不支持") == true)
    }

    @Test
    fun `testConnection returns success on 200`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{}"""))
        server.start()

        val result = manager.testConnection(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrDefault(false))
    }

    @Test
    fun `testConnection returns failure on non-200`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500))
        server.start()

        val result = manager.testConnection(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isFailure)
    }

    @Test
    fun `getVendors returns 6 items including custom`() {
        val vendors = manager.getVendors()
        assertEquals(6, vendors.size)
        assertTrue(vendors.last().isCustom)
    }
}
