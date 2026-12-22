package com.carvolf.carvolfbms.app.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.carvolf.carvolfbms.app.ghostm.tokens.GmMotion
import com.carvolf.carvolfbms.app.ghostm.tokens.SPLASH_BACKGROUND
import com.carvolf.carvolfbms.app.ghostm.tokens.SplashArt
import com.carvolf.carvolfbms.app.ghostm.tokens.SplashPath
import kotlinx.coroutines.flow.first
import kotlin.math.min

/*
 * The launch intro, drawn in Compose so the app needs no Lottie player. The artwork is design/splash-screen.svg:
 * lengths are its units, and times are frames, 60 a second.
 */
private const val LAST_FRAME = 180f
private const val LAST_FRAME_MS = 3_000
/** Everything has arrived; from here the picture only holds. */
private const val SETTLED_FRAME = 140f
/** The picture starts to fade here, and is gone by the last frame. */
private const val LEAVING_FRAME = 168f

private const val ART_WIDTH = 432f
private const val ART_HEIGHT = 920f
private val LOGO_CENTER = Offset(216f, 279.2f)
private const val LOGO_TOP = 240f
private const val NAME_BOTTOM = 286.4f
private const val NAME_MIDDLE = 263.2f
private const val STRIPES_MIDDLE = 310.4f
/** How the edges that uncover the logo lean: level for the V, then as its letters and its stripes do. */
private val FLAT = Offset(1f, 0f)
private val LETTER_SLANT = Offset(15f, -38f)
private val STRIPE_SLANT = Offset(6.4f, -10f)
/** Longer than the logo in any direction, so an edge always spans it. */
private const val REACH = 1_000f
private val CREDIT_CENTER = Offset(216f, 787.4f)
private const val CREDIT_HALF_HEIGHT = 26f
/** On tablets the artwork stops growing here, at a logo about 450dp wide. */
private const val MAX_ZOOM = 1.4f

private val EaseOut = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/**
 * Plays the CarVolf intro once over the app and holds its last picture until the app is [ready], so a launch never
 * shows a loading screen. Then it fades away: the picture first, then the white behind it, so its logo never shows
 * over the screen it uncovers. [onSettled] comes when the picture stops moving
 * (the app can build its first screen behind it without dropping frames), [onFinished] when the intro is gone.
 * With animations turned off on the phone it goes straight to the app. It blocks touches while it shows.
 */
@Composable
fun SplashIntro(ready: Boolean, onSettled: () -> Unit, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val art = remember { SplashArt() }
    val frame = remember { Animatable(0f) }
    val picture = remember { Animatable(1f) }
    val background = remember { Animatable(1f) }
    val appReady by rememberUpdatedState(ready)
    val settled by rememberUpdatedState(onSettled)
    val finished by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        frame.animateTo(SETTLED_FRAME, tween(milliseconds(SETTLED_FRAME), easing = LinearEasing))
        settled()
        frame.animateTo(LEAVING_FRAME, tween(milliseconds(LEAVING_FRAME - SETTLED_FRAME), easing = LinearEasing))
        snapshotFlow { appReady }.first { it }
        picture.animateTo(0f, tween(milliseconds(LAST_FRAME - LEAVING_FRAME), easing = GmMotion.easeExit))
        background.animateTo(0f, tween(GmMotion.slow, easing = GmMotion.easeExit))
        finished()
    }
    val navigationBars = WindowInsets.navigationBars
    Box(
        modifier.fillMaxSize()
            .graphicsLayer { alpha = background.value }
            .background(SPLASH_BACKGROUND)
            .pointerInput(Unit) {}
            .clearAndSetSemantics { contentDescription = "CarVolf Garage. Powered by Tota Mistri." },
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = picture.value }) {
            drawSplash(art, frame.value, bottomInset = navigationBars.getBottom(this).toFloat())
        }
    }
}

/**
 * The intro at [frame]. The logo and the credit are placed separately, as shares of the height, so tablets and
 * landscape keep both; on a phone they land where the artwork has them.
 */
internal fun DrawScope.drawSplash(art: SplashArt, frame: Float, bottomInset: Float = 0f) {
    val zoom = min(min(size.width, size.height) / ART_WIDTH, MAX_ZOOM * density)
    val creditY = min(size.height * CREDIT_CENTER.y / ART_HEIGHT, size.height - bottomInset - CREDIT_HALF_HEIGHT * zoom)
    artwork(LOGO_CENTER, Offset(size.width / 2, size.height * LOGO_CENTER.y / ART_HEIGHT), zoom) { logo(art, frame) }
    artwork(CREDIT_CENTER, Offset(size.width / 2, creditY), zoom) {
        val left = 1f - progress(frame, 105f, 140f, EaseOut)
        translate(top = 8f * left) { paths(art.credit, alpha = 1f - left) }
    }
}

private fun DrawScope.logo(art: SplashArt, frame: Float) {
    // The V is drawn first, as a tick: down its left arm, then up its right one.
    reveal(progress(frame, 6f, 22f, LinearEasing), Offset(216f, LOGO_TOP), Offset(216f, NAME_BOTTOM), FLAT) { paths(art.tickDown) }
    reveal(progress(frame, 22f, 50f, EaseOut), Offset(256f, NAME_BOTTOM), Offset(256f, LOGO_TOP), FLAT) { paths(art.tickUp) }

    // The rest of the name is uncovered outwards from it, both ways at once.
    val name = progress(frame, 40f, 85f, EaseInOut)
    reveal(name, Offset(212f, NAME_MIDDLE), Offset(48f, NAME_MIDDLE), LETTER_SLANT) { paths(art.left) }
    reveal(name, Offset(264f, NAME_MIDDLE), Offset(388f, NAME_MIDDLE), LETTER_SLANT) { paths(art.right) }

    // Then the stripes and GARAGE from the left, the way the loading logo fills (GmLogoLoader).
    reveal(progress(frame, 70f, 115f, EaseInOut), Offset(44f, STRIPES_MIDDLE), Offset(390f, STRIPES_MIDDLE), STRIPE_SLANT) { paths(art.underline) }
}

/**
 * Uncovers [content] behind an edge that travels [from] one point [to] another, and lies along [slant].
 * [progress] 0 draws nothing and 1 draws it whole.
 */
private fun DrawScope.reveal(progress: Float, from: Offset, to: Offset, slant: Offset, content: DrawScope.() -> Unit) {
    if (progress <= 0f) return
    if (progress >= 1f) return content()
    val at = from + (to - from) * progress
    val along = slant * (REACH / slant.getDistance())
    val back = (from - to) * (REACH / (from - to).getDistance())
    val uncovered = Path().apply {
        listOf(at + along, at - along, at - along + back, at + along + back).forEachIndexed { i, corner ->
            if (i == 0) moveTo(corner.x, corner.y) else lineTo(corner.x, corner.y)
        }
        close()
    }
    clipPath(uncovered) { content() }
}

private fun DrawScope.paths(paths: List<SplashPath>, alpha: Float = 1f) {
    if (alpha > 0f) paths.forEach { drawPath(it.path, it.color, alpha) }
}

/** Draws in artwork units, with the artwork's [center] at [at] on the screen. */
private fun DrawScope.artwork(center: Offset, at: Offset, zoom: Float, content: DrawScope.() -> Unit) = withTransform({
    translate(at.x, at.y)
    scale(zoom, zoom, pivot = Offset.Zero)
    translate(-center.x, -center.y)
}) { content() }

private fun milliseconds(frames: Float): Int = (LAST_FRAME_MS * frames / LAST_FRAME).toInt()

private fun progress(frame: Float, start: Float, end: Float, easing: Easing): Float =
    easing.transform(((frame - start) / (end - start)).coerceIn(0f, 1f))
