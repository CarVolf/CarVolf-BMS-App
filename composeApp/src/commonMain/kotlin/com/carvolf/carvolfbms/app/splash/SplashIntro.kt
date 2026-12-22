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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
import kotlin.math.min

/*
 * The launch intro: design/splash-animated.json redrawn in Compose, so the app needs no Lottie player.
 * Times are that file's frames (60 a second) and lengths its artwork units, so the two can be compared.
 */
private const val LAST_FRAME = 180f
private const val LAST_FRAME_MS = 3_000
/** Everything has arrived; from here the picture only holds. */
private const val SETTLED_FRAME = 140f

private const val ART_WIDTH = 432f
private const val ART_HEIGHT = 920f
private const val LOGO_RIGHT = 396f
private val LOGO_CENTER = Offset(216f, 291.9f)
private val CREDIT_CENTER = Offset(216f, 787.4f)
private const val CREDIT_HALF_HEIGHT = 26f
/** On tablets the artwork stops growing here, at a logo about 500dp wide. */
private const val MAX_ZOOM = 1.4f

private val EaseOut = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
/** The car arriving: most of the way at once, then a long brake. */
private val EaseBrake = CubicBezierEasing(0.12f, 0.8f, 0.3f, 1f)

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
 * landscape keep both; on a phone they land where the artwork has them.
 */
internal fun DrawScope.drawSplash(art: SplashArt, frame: Float, bottomInset: Float = 0f) {
    val zoom = min(min(size.width, size.height) / ART_WIDTH, MAX_ZOOM * density)
    val creditY = min(size.height * CREDIT_CENTER.y / ART_HEIGHT, size.height - bottomInset - CREDIT_HALF_HEIGHT * zoom)
    // The car starts with its nose at the left edge of the screen, however wide that is.
    val run = LOGO_RIGHT - LOGO_CENTER.x + size.width / 2 / zoom
    artwork(LOGO_CENTER, Offset(size.width / 2, size.height * LOGO_CENTER.y / ART_HEIGHT), zoom) { logo(art, frame, run) }
    artwork(CREDIT_CENTER, Offset(size.width / 2, creditY), zoom) {
        val left = 1f - progress(frame, 105f, 140f, EaseOut)
        translate(top = 8f * left) { paths(art.credit, alpha = 1f - left) }
    }
}

private fun DrawScope.logo(art: SplashArt, frame: Float, run: Float) {
    // The car drives in from the left and brakes, with three streaks fading behind its tail light.
    val (white, red) = art.car.map { it.color }
    val blue = art.underline.first().color
    streak(frame, run, lag = 0f, y = 227.6f, length = 210f, thickness = 2.6f, blue)
    streak(frame, run, lag = 3f, y = 257.6f, length = 300f, thickness = 3.4f, red)
    streak(frame, run, lag = 6f, y = 282f, length = 172.5f, thickness = 2.2f, white)
    translate(left = -run * (1f - progress(frame, 0f, 75f, EaseBrake))) { paths(art.car) }

    // The name, then the bars, stripes and GARAGE, are uncovered in its wake.
    wipe(progress(frame, 40f, 90f, EaseInOut), top = 299f, bottom = 364f, fromX = 21f, toX = 441f, slant = 19f) { paths(art.wordmark) }
    wipe(progress(frame, 60f, 105f, EaseInOut), top = 370f, bottom = 395f, fromX = 23f, toX = 415f, slant = 9f) { paths(art.underline) }
}

/** A line that follows the car, [lag] frames behind it, and fades before the car stops. */
private fun DrawScope.streak(frame: Float, run: Float, lag: Float, y: Float, length: Float, thickness: Float, color: Color) {
    val alpha = 0.9f * (1f - progress(frame, 20f + lag, 60f + lag, LinearEasing))
    if (alpha <= 0f) return
    val end = 25f - run * (1f - progress(frame, 0f, 75f + lag, EaseBrake))
    drawRect(color, topLeft = Offset(end - length, y - thickness / 2), size = Size(length, thickness), alpha = alpha)
}

/** Uncovers [content] left to right behind a slanted edge; [progress] 1 draws it whole. */
private fun DrawScope.wipe(progress: Float, top: Float, bottom: Float, fromX: Float, toX: Float, slant: Float, content: DrawScope.() -> Unit) {
    if (progress <= 0f) return
    if (progress >= 1f) return content()
    val x = fromX + (toX - fromX) * progress
    val edge = Path().apply {
        moveTo(-LOGO_RIGHT, top)
        lineTo(x + slant, top)
        lineTo(x - slant, bottom)
        lineTo(-LOGO_RIGHT, bottom)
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
