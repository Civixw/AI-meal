package com.recipe.ai.data.remote.ai

import org.junit.Assert.*
import org.junit.Test

class VendorPresetsTest {

    @Test
    fun `all vendors have non-empty name`() {
        VendorPreset.all().forEach { vendor ->
            assertTrue("${vendor.name} has empty name", vendor.name.isNotEmpty())
        }
    }

    @Test
    fun `all vendors have URL starting with https`() {
        VendorPreset.all().forEach { vendor ->
            assertTrue(
                "${vendor.name} URL not https: ${vendor.baseUrl}",
                vendor.baseUrl.startsWith("https://")
            )
        }
    }

    @Test
    fun `all vendors have non-empty vision model`() {
        VendorPreset.all().forEach { vendor ->
            assertTrue("${vendor.name} has empty visionModel", vendor.visionModel.isNotEmpty())
        }
    }

    @Test
    fun `all vendors have non-empty text model`() {
        VendorPreset.all().forEach { vendor ->
            assertTrue("${vendor.name} has empty textModel", vendor.textModel.isNotEmpty())
        }
    }

    @Test
    fun `exactly 3 vendors`() {
        assertEquals(3, VendorPreset.all().size)
    }
}
