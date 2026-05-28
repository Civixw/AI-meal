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
    fun `non-custom vendors have URL starting with https`() {
        VendorPreset.all().filter { !it.isCustom }.forEach { vendor ->
            assertTrue(
                "${vendor.name} URL not https: ${vendor.baseUrl}",
                vendor.baseUrl.startsWith("https://")
            )
        }
    }

    @Test
    fun `custom vendor has empty URL`() {
        val custom = VendorPreset.custom()
        assertTrue(custom.isCustom)
        assertEquals("", custom.baseUrl)
    }

    @Test
    fun `exactly 5 vendors plus 1 custom`() {
        val all = VendorPreset.all()
        assertEquals(6, all.size)
        assertEquals(5, all.count { !it.isCustom })
        assertEquals(1, all.count { it.isCustom })
    }
}
