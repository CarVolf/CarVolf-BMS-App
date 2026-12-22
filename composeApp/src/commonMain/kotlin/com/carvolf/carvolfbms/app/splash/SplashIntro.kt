package com.carvolf.carvolfbms.app.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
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
import kotlin.math.min

/*
 * The launch intro: design/splash-animated.json redrawn in Compose, so the app needs no Lottie player.
 * Times are that file's frames (60 a second) and lengths its artwork units, so the two can be compared.
 */
private const val LAST_FRAME = 132f
private const val LAST_FRAME_MS = 2_200
/** Everything has arrived; from here the picture only holds. */
private const val SETTLED_FRAME = 96f

private const val ART_WIDTH = 1600f
private const val ART_HEIGHT = 3523f
private val LOGO_CENTER = Offset(800f, 879.6f)
private val CREDIT_CENTER = Offset(800f, 3227.7f)
private const val CREDIT_HALF_HEIGHT = 86f
/** The credit sits this much higher than in the SVG, clear of the navigation bar. */
private const val CREDIT_RAISE = 100f
private val EYE_CENTER = Offset(1148.4f, 743.9f)

private val EaseOut = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/**
 * Plays the CarVolf intro once over the app, then fades away. [onSettled] comes when the picture stops moving
 * (the app can build its first screen behind it without dropping frames), [onFinished] when the intro is gone.
 * With animations turned off on the phone it goes straight to the app. It blocks touches while it shows.
 */
@Composable
fun SplashIntro(onSettled: () -> Unit, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val art = remember { SplashArt() }
    val frame = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    val settled by rememberUpdatedState(onSettled)
    val finished by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        val settledMs = (LAST_FRAME_MS * SETTLED_FRAME / LAST_FRAME).toInt()
        frame.animateTo(SETTLED_FRAME, tween(settledMs, easing = LinearEasing))
        settled()
        frame.animateTo(LAST_FRAME, tween(LAST_FRAME_MS - settledMs, easing = LinearEasing))
        fade.animateTo(0f, tween(GmMotion.slow, easing = GmMotion.easeExit))
        finished()
    }
    val navigationBars = WindowInsets.navigationBars
    Canvas(
        modifier.fillMaxSize()
            .graphicsLayer { alpha = fade.value }
            .background(SPLASH_BACKGROUND)
            .pointerInput(Unit) {}
            .clearAndSetSemantics { contentDescription = "CarVolf Garage. Powered by Tota Mistri." },
    ) {
        drawSplash(art, frame.value, bottomInset = navigationBars.getBottom(this).toFloat())
    }
}

/**
 * The intro at [frame]. The logo and the credit are placed separately, as shares of the height, so tablets and
 * landscape keep both; on a phone the logo lands where the artwork has it and the credit [CREDIT_RAISE] above.
 */
internal fun DrawScope.drawSplash(art: SplashArt, frame: Float, bottomInset: Float = 0f) {
    val zoom = min(size.width, size.height) / ART_WIDTH
    val creditY = min(size.height * (CREDIT_CENTER.y - CREDIT_RAISE) / ART_HEIGHT, size.height - bottomInset - CREDIT_HALF_HEIGHT * zoom)
    artwork(LOGO_CENTER, Offset(size.width / 2, size.height * LOGO_CENTER.y / ART_HEIGHT), zoom) { logo(art, frame) }
    artwork(CREDIT_CENTER, Offset(size.width / 2, creditY), zoom) { arriving(art.credit, frame, start = 72f, fade = 24f, slide = 24f, from = Offset(0f, 30f)) }
}

private fun DrawScope.logo(art: SplashArt, frame: Float) {
    // The car and wolf, uncovered from the tail light to the nose, then the eye lights up.
    val drift = -50f * (1f - progress(frame, 0f, 48f, EaseOut))
    translate(left = drift) {
        wipe(progress(frame, 0f, 39f, EaseInOut), top = 590f, bottom = 910f, fromX = 330f, toX = 1420f, slant = 110f) { paths(art.wolf) }
    }
    scale(0.3f + 0.7f * progress(frame, 42f, 57f, EaseOut), pivot = EYE_CENTER) { paths(art.eye, progress(frame, 42f, 49.2f, EaseOut)) }

    // The two arms of the V come together among the letters.
    arriving(art.vRight, frame, start = 36f, fade = 12f, slide = 24f, from = Offset(56f, -79f))
    arriving(art.vLeft, frame, start = 36f, fade = 12f, slide = 24f, from = Offset(-46f, -78f))
    letter(art.letterC, frame, start = 25.2f)
    letter(art.letterA, frame, start = 28.2f)
    letter(art.letterR, frame, start = 31.2f)
    letter(art.letterO, frame, start = 37.2f)
    letter(art.letterL, frame, start = 40.2f)
    letter(art.letterF, frame, start = 43.2f)

    // Bars, stripes and GARAGE.
    wipe(progress(frame, 51f, 78f, EaseInOut), top = 1075f, bottom = 1155f, fromX = 285f, toX = 1330f, slant = 25f) { paths(art.underline) }
}

private fun DrawScope.letter(paths: List<SplashPath>, frame: Float, start: Float) =
    arriving(paths, frame, start, fade = 15f, slide = 24f, from = Offset(-50f, 0f))

/** Draws [paths] fading in over [fade] frames while they slide home from [from] over [slide] frames. */
private fun DrawScope.arriving(paths: List<SplashPath>, frame: Float, start: Float, fade: Float, slide: Float, from: Offset) {
    val left = 1f - progress(frame, start, start + slide, EaseOut)
    translate(from.x * left, from.y * left) { paths(paths, progress(frame, start, start + fade, EaseOut)) }
}

/** Uncovers [content] left to right behind a slanted edge; [progress] 1 draws it whole. */
private fun DrawScope.wipe(progress: Float, top: Float, bottom: Float, fromX: Float, toX: Float, slant: Float, content: DrawScope.() -> Unit) {
    if (progress <= 0f) return
    if (progress >= 1f) return content()
    val x = fromX + (toX - fromX) * progress
    val edge = Path().apply {
        moveTo(0f, top)
        lineTo(x + slant, top)
        lineTo(x - slant, bottom)
        lineTo(0f, bottom)
        close()
    }
    clipPath(edge) { content() }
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

private fun progress(frame: Float, start: Float, end: Float, easing: Easing): Float =
    easing.transform(((frame - start) / (end - start)).coerceIn(0f, 1f))
