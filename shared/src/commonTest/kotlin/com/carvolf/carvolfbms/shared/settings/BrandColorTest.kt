package com.carvolf.carvolfbms.shared.settings

import com.carvolf.carvolfbms.shared.api.Me
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BrandColorTest {
    private val samples = listOf(0xE11D48, 0x1C70D4, 0xFFD600, 0x00FF88, 0x111111, 0xFFFFFF, 0x7C3AED, 0xF97316)

    @Test
    fun parsesOnlySixDigitHex() {
        assertEquals(0xE11D48, parseBrandColor("#E11D48"))
        assertEquals(0xE11D48, parseBrandColor("#e11d48"))
        assertNull(parseBrandColor(null))
        assertNull(parseBrandColor("E11D48"))
        assertNull(parseBrandColor("#E11"))
        assertNull(parseBrandColor("#E11D48FF"))
        assertNull(parseBrandColor("#GGGGGG"))
    }

    @Test
    fun aReadableBrandIsUsedAsItIsInLight() {
        assertEquals(0xE11D48, brandShades(0xE11D48, dark = false).primary)
        assertEquals(0x1C70D4, brandShades(0x1C70D4, dark = false).primary)
    }

    @Test
    fun everyBrandStaysReadableInBothThemes() {
        for (brand in samples) {
            val light = brandShades(brand, dark = false)
            assertTrue(contrast(light.primary, 0xF6F8F9) >= 3.0, "light fill ${brand.toString(16)}")
            assertTrue(contrast(light.onPrimary, light.primary) >= 4.5, "light text on fill ${brand.toString(16)}")
            assertTrue(contrast(light.textLink, 0xFFFFFF) >= 4.5, "light link ${brand.toString(16)}")

            val dark = brandShades(brand, dark = true)
            assertTrue(contrast(dark.primary, 0x131416) >= 3.0, "dark fill ${brand.toString(16)}")
            assertTrue(contrast(dark.onPrimary, dark.primary) >= 4.5, "dark text on fill ${brand.toString(16)}")
            assertTrue(contrast(dark.textLink, 0x1E1F23) >= 4.5, "dark link ${brand.toString(16)}")
        }
    }

    @Test
    fun aPaleBrandIsDarkenedInLight() {
        val yellow = brandShades(0xFFD600, dark = false)
        assertTrue(yellow.primary != 0xFFD600)
    }

    @Test
    fun contrastMatchesWcag() {
        assertEquals(21.0, contrast(0x000000, 0xFFFFFF), 0.01)
        assertEquals(1.0, contrast(0x777777, 0x777777), 0.001)
    }

    @Test
    fun meReadsTheGarageBrandColour() {
        val json = Json { ignoreUnknownKeys = true }
        val me = json.decodeFromString<Me>(
            """{"user":{"id":"u1","name":"A","email":"a@x.in"},"garage":{"id":"g1","name":"G","code":"G1","status":"active","brandColor":"#E11D48"}}""",
        )
        assertEquals("#E11D48", me.garage?.brandColor)
        val plain = json.decodeFromString<Me>("""{"user":{"id":"u1","name":"A","email":"a@x.in"},"garage":{"id":"g1","name":"G","code":"G1","status":"active"}}""")
        assertNull(plain.garage?.brandColor)
    }
}
