package com.carvolf.carvolfbms.shared.images

/** Upload size limits. A KB is 1,024 bytes. */
object ImageLimits {
    /** Every photo the app uploads (inspection points and the rest). */
    const val PHOTO_MAX_BYTES = 256 * 1024
    /** The garage owner's logo. */
    const val LOGO_MAX_BYTES = 512 * 1024
    /** Photos start at this many pixels on the long side. */
    const val PHOTO_LONG_SIDE = 1600
}

/** Settings for [fitToBytes]. The defaults suit photos. */
data class FitOptions(
    val maxBytes: Int,
    val longSide: Int = ImageLimits.PHOTO_LONG_SIDE,
    /** Below this JPEG quality artefacts show, so the size comes down by scaling instead. */
    val minQuality: Int = 60,
    val maxQuality: Int = 92,
    /** Each step down multiplies the long side by this. */
    val scaleStep: Float = 0.85f,
    /** Never smaller than this on the long side; at this size the quality may drop to [floorQuality]. */
    val minLongSide: Int = 640,
    val floorQuality: Int = 40,
)

/**
 * Finds the best-looking encoding that fits [FitOptions.maxBytes]: the largest size first, at the highest quality
 * that fits (a binary search, since a lower quality never makes a bigger file). When no quality from
 * [FitOptions.minQuality] up fits, the image is scaled down a step and searched again. [encode] takes the long side
 * in pixels (never more than the source's [sourceLongSide]) and a JPEG quality, and returns the encoded bytes.
 * The result can still be over the limit only for an image that is over it at [FitOptions.minLongSide] and
 * [FitOptions.floorQuality]; the caller decides what to do then.
 */
fun fitToBytes(sourceLongSide: Int, options: FitOptions, encode: (longSide: Int, quality: Int) -> ByteArray): ByteArray {
    var side = minOf(sourceLongSide, options.longSide).coerceAtLeast(1)
    while (true) {
        // Already small enough at full quality: nothing to trade away.
        val best = encode(side, options.maxQuality)
        if (best.size <= options.maxBytes) return best
        bestQualityThatFits(side, options.minQuality, options.maxQuality - 1, options.maxBytes, encode)?.let { return it }
        val next = (side * options.scaleStep).toInt()
        if (next < options.minLongSide || next == side) break
        side = next
    }
    // Smallest size: allow the quality down to the floor before giving up.
    return bestQualityThatFits(side, options.floorQuality, options.minQuality - 1, options.maxBytes, encode)
        ?: encode(side, options.floorQuality)
}

private fun bestQualityThatFits(side: Int, low: Int, high: Int, maxBytes: Int, encode: (Int, Int) -> ByteArray): ByteArray? {
    var lo = low
    var hi = high
    var found: ByteArray? = null
    while (lo <= hi) {
        val mid = (lo + hi) / 2
        val bytes = encode(side, mid)
        if (bytes.size <= maxBytes) {
            found = bytes
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    return found
}
