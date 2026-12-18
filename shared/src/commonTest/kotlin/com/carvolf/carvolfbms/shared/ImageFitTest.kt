package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.images.FitOptions
import com.carvolf.carvolfbms.shared.images.ImageLimits
import com.carvolf.carvolfbms.shared.images.fitToBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImageFitTest {
    /** A pretend JPEG encoder: size grows with the pixel count and the quality, and records what it was asked. */
    private class FakeEncoder(private val bytesPerPixelAtFull: Double) {
        val calls = mutableListOf<Pair<Int, Int>>()
        fun encode(side: Int, quality: Int): ByteArray {
            calls += side to quality
            val pixels = side.toDouble() * side * 3 / 4
            return ByteArray((pixels * bytesPerPixelAtFull * quality / 100).toInt())
        }
    }

    private val photo = FitOptions(ImageLimits.PHOTO_MAX_BYTES)

    @Test
    fun aSmallImageKeepsFullQualityAndSize() {
        val enc = FakeEncoder(0.05)
        val out = fitToBytes(1200, photo, enc::encode)
        assertEquals(listOf(1200 to 92), enc.calls)
        assertTrue(out.size <= ImageLimits.PHOTO_MAX_BYTES)
    }

    @Test
    fun picksTheHighestQualityThatFitsAtFullSize() {
        // 1600 px at quality q is 0.192 * 1600² * 0.75 * q / 100 ≈ 3,686 q bytes: q 71 fits 256 KB, q 72 doesn't.
        val reference = FakeEncoder(0.192)
        assertTrue(reference.encode(1600, 71).size <= ImageLimits.PHOTO_MAX_BYTES)
        assertTrue(reference.encode(1600, 72).size > ImageLimits.PHOTO_MAX_BYTES)
        val out = fitToBytes(4000, photo, FakeEncoder(0.192)::encode)
        assertEquals(reference.encode(1600, 71).size, out.size)
    }

    @Test
    fun scalesDownRatherThanDroppingBelowTheMinimumQuality() {
        val enc = FakeEncoder(0.5)
        val out = fitToBytes(1600, photo, enc::encode)
        assertTrue(out.size <= ImageLimits.PHOTO_MAX_BYTES)
        assertTrue(enc.calls.all { (_, q) -> q >= 60 }, "Never went below quality 60 while it could still scale")
        assertTrue(enc.calls.any { (s, _) -> s < 1600 })
    }

    @Test
    fun theLogoGetsItsOwnLimit() {
        val enc = FakeEncoder(0.3)
        val out = fitToBytes(1600, FitOptions(ImageLimits.LOGO_MAX_BYTES), enc::encode)
        assertTrue(out.size <= ImageLimits.LOGO_MAX_BYTES)
        assertTrue(out.size > ImageLimits.PHOTO_MAX_BYTES, "Uses the room the larger limit gives")
    }

    @Test
    fun anImpossibleImageEndsAtTheSmallestSizeAndFloorQuality() {
        val enc = FakeEncoder(50.0)
        fitToBytes(1600, photo, enc::encode)
        val (side, quality) = enc.calls.last()
        assertEquals(40, quality)
        // 1600 → 1360 → 1156 → 982 → 834 → 708; one more step would be under 640.
        assertEquals(708, side)
    }
}
