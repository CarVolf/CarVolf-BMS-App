package com.carvolf.carvolfbms.app.design.components

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/*
 * The bottom navigation's icons: Iconsax line icons (1.5dp strokes) and their filled versions, taken from the
 * CarVolf navigation bar design (Desktop/Navigation Bar.svg) so the bar matches it. Path data is the design's
 * own, moved onto a 24 x 24 grid with a group translation. Home outlined, the wallet and the clipboard aren't in
 * the design; they are drawn in the same style. Draw them with Icon(tint = …): every path is one colour.
 */

private val Ink = SolidColor(androidx.compose.ui.graphics.Color.Black)

private fun icon(name: String, translationX: Float = 0f, translationY: Float = 0f, paths: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addGroup(translationX = translationX, translationY = translationY)
        .apply(paths)
        .clearGroup()
        .build()

/** Home, outlined: the line version of [NavHomeFilled], drawn to match the design (Iconsax home-2). */
val NavHome: ImageVector by lazy {
    icon("NavHome") {
        addPath(pathData = addPathNodes("M9.02 2.84L3.63 7.04C2.73 7.74 2 9.23 2 10.36V17.77C2 20.09 3.89 21.99 6.21 21.99H17.79C20.11 21.99 22 20.09 22 17.78V10.5C22 9.29 21.19 7.74 20.2 7.05L14.02 2.72C12.62 1.74 10.37 1.79 9.02 2.84Z"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M12 17.99V14.99"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }
}

/** NavHomeFilled, from the CarVolf navigation bar design (Iconsax). */
val NavHomeFilled: ImageVector by lazy {
    icon("NavHomeFilled", translationX = -96.000f, translationY = -35.190f) {
        addPath(pathData = addPathNodes("M116.04 42.3199L110.28 38.2899C108.71 37.1899 106.3 37.2499 104.79 38.4199L99.78 42.3299C98.78 43.1099 97.99 44.7099 97.99 45.9699V52.8699C97.99 55.4199 100.06 57.4999 102.61 57.4999H113.39C115.94 57.4999 118.01 55.4299 118.01 52.8799V46.0999C118.01 44.7499 117.14 43.0899 116.04 42.3199ZM108.75 53.4999C108.75 53.9099 108.41 54.2499 108 54.2499C107.59 54.2499 107.25 53.9099 107.25 53.4999V50.4999C107.25 50.0899 107.59 49.7499 108 49.7499C108.41 49.7499 108.75 50.0899 108.75 50.4999V53.4999Z"), fill = Ink)
    }
}

/** Payments, outlined: a wallet in the design's line style (Iconsax empty-wallet). */
val NavWallet: ImageVector by lazy {
    icon("NavWallet") {
        addPath(pathData = addPathNodes("M18.04 13.55C17.62 13.96 17.38 14.55 17.44 15.18C17.53 16.26 18.52 17.05 19.6 17.05H21.5V18.24C21.5 20.31 19.81 22 17.74 22H6.26C4.19 22 2.5 20.31 2.5 18.24V11.51C2.5 9.44 4.19 7.75 6.26 7.75H17.74C19.81 7.75 21.5 9.44 21.5 11.51V12.95H19.48C18.92 12.95 18.41 13.17 18.04 13.55Z"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M2.5 12.41V7.84C2.5 6.65 3.23 5.59 4.34 5.17L12.28 2.17C13.52 1.7 14.85 2.62 14.85 3.95V7.75"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M22.56 13.97V16.03C22.56 16.58 22.12 17.03 21.56 17.05H19.6C18.52 17.05 17.53 16.26 17.44 15.18C17.38 14.55 17.62 13.96 18.04 13.55C18.41 13.17 18.92 12.95 19.48 12.95H21.56C22.12 12.97 22.56 13.42 22.56 13.97Z"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M7 12H14"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }
}

/** Payments, selected: the wallet filled, slot and flap kept as lines. */
val NavWalletFilled: ImageVector by lazy {
    icon("NavWalletFilled") {
        addPath(pathData = addPathNodes("M18.04 13.55C17.62 13.96 17.38 14.55 17.44 15.18C17.53 16.26 18.52 17.05 19.6 17.05H21.5V18.24C21.5 20.31 19.81 22 17.74 22H6.26C4.19 22 2.5 20.31 2.5 18.24V11.51C2.5 9.44 4.19 7.75 6.26 7.75H17.74C19.81 7.75 21.5 9.44 21.5 11.51V12.95H19.48C18.92 12.95 18.41 13.17 18.04 13.55Z"), fill = Ink)
        addPath(pathData = addPathNodes("M22.56 13.97V16.03C22.56 16.58 22.12 17.03 21.56 17.05H19.6C18.52 17.05 17.53 16.26 17.44 15.18C17.38 14.55 17.62 13.96 18.04 13.55C18.41 13.17 18.92 12.95 19.48 12.95H21.56C22.12 12.97 22.56 13.42 22.56 13.97Z"), fill = Ink)
        addPath(pathData = addPathNodes("M2.5 12.41V7.84C2.5 6.65 3.23 5.59 4.34 5.17L12.28 2.17C13.52 1.7 14.85 2.62 14.85 3.95V7.75"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }
}

/** Job Cards, outlined: a clipboard in the design's line style (Iconsax clipboard-text). */
val NavClipboard: ImageVector by lazy {
    icon("NavClipboard") {
        addPath(pathData = addPathNodes("M8 12.2H15"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M8 16.2H12.38"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M10 6H14C16 6 16 5 16 4C16 2 15 2 14 2H10C9 2 8 2 8 4C8 6 9 6 10 6Z"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M16 4.02C19.33 4.2 21 5.43 21 10V16C21 20 20 22 15 22H9C4 22 3 20 3 16V10C3 5.44 4.67 4.2 8 4.02"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }
}

/** Job Cards, selected: the clipboard filled, its text lines cut out. */
val NavClipboardFilled: ImageVector by lazy {
    icon("NavClipboardFilled") {
        addPath(pathData = addPathNodes("M10 6H14C16 6 16 5 16 4C16 2 15 2 14 2H10C9 2 8 2 8 4C8 6 9 6 10 6Z"), fill = Ink)
        addPath(pathData = addPathNodes("M16.75 4.06C19.75 4.45 21.75 5.95 21.75 10V16C21.75 20.4 20.4 22.75 15 22.75H9C3.6 22.75 2.25 20.4 2.25 16V10C2.25 5.95 4.25 4.45 7.25 4.06C7.3 5.75 7.95 6.75 10 6.75H14C16.05 6.75 16.7 5.75 16.75 4.06Z M8 11.45A0.75 0.75 0 0 0 8 12.95H15A0.75 0.75 0 0 0 15 11.45Z M8 15.45A0.75 0.75 0 0 0 8 16.95H12.38A0.75 0.75 0 0 0 12.38 15.45Z"), fill = Ink, pathFillType = PathFillType.EvenOdd)
    }
}

/** NavBasket, from the CarVolf navigation bar design (Iconsax). */
val NavBasket: ImageVector by lazy {
    icon("NavBasket", translationX = -271.833f, translationY = -64.500f) {
        addPath(pathData = addPathNodes("M280.643 66.5L277.023 70.13"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M287.023 66.5L290.643 70.13"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M273.833 72.3501C273.833 70.5001 274.823 70.3501 276.053 70.3501H291.613C292.843 70.3501 293.833 70.5001 293.833 72.3501C293.833 74.5001 292.843 74.3501 291.613 74.3501H276.053C274.823 74.3501 273.833 74.5001 273.833 72.3501Z"), stroke = Ink, strokeLineWidth = 1.5f)
        addPath(pathData = addPathNodes("M281.593 78.5V82.05"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round)
        addPath(pathData = addPathNodes("M286.193 78.5V82.05"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round)
        addPath(pathData = addPathNodes("M275.333 74.5L276.743 83.14C277.063 85.08 277.833 86.5 280.693 86.5H286.723C289.833 86.5 290.293 85.14 290.653 83.26L292.333 74.5"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round)
    }
}

/** NavBasketFilled, from the CarVolf navigation bar design (Iconsax). */
val NavBasketFilled: ImageVector by lazy {
    icon("NavBasketFilled", translationX = -264.000f, translationY = -317.430f) {
        addPath(pathData = addPathNodes("M283.24 323.08H282.84L279.46 319.7C279.19 319.43 278.75 319.43 278.47 319.7C278.2 319.97 278.2 320.41 278.47 320.69L280.86 323.08H271.14L273.53 320.69C273.8 320.42 273.8 319.98 273.53 319.7C273.26 319.43 272.82 319.43 272.54 319.7L269.17 323.08H268.77C267.87 323.08 266 323.08 266 325.64C266 326.61 266.2 327.25 266.62 327.67C266.86 327.92 267.15 328.05 267.46 328.12C267.75 328.19 268.06 328.2 268.36 328.2H283.64C283.95 328.2 284.24 328.18 284.52 328.12C285.36 327.92 286 327.32 286 325.64C286 323.08 284.13 323.08 283.24 323.08Z"), fill = Ink)
        addPath(pathData = addPathNodes("M283.05 329.5H268.87C268.25 329.5 267.78 330.05 267.88 330.66L268.72 335.8C269 337.52 269.75 339.5 273.08 339.5H278.69C282.06 339.5 282.66 337.81 283.02 335.92L284.03 330.69C284.15 330.07 283.68 329.5 283.05 329.5ZM274.61 335.95C274.61 336.34 274.3 336.65 273.92 336.65C273.53 336.65 273.22 336.34 273.22 335.95V332.65C273.22 332.27 273.53 331.95 273.92 331.95C274.3 331.95 274.61 332.27 274.61 332.65V335.95ZM278.89 335.95C278.89 336.34 278.58 336.65 278.19 336.65C277.81 336.65 277.49 336.34 277.49 335.95V332.65C277.49 332.27 277.81 331.95 278.19 331.95C278.58 331.95 278.89 332.27 278.89 332.65V335.95Z"), fill = Ink)
    }
}

/** NavProfile, from the CarVolf navigation bar design (Iconsax). */
val NavProfile: ImageVector by lazy {
    icon("NavProfile", translationX = -356.500f, translationY = -64.500f) {
        addPath(pathData = addPathNodes("M373.5 71.5C373.5 74.2614 371.261 76.5 368.5 76.5C365.739 76.5 363.5 74.2614 363.5 71.5C363.5 68.7386 365.739 66.5 368.5 66.5C371.261 66.5 373.5 68.7386 373.5 71.5Z"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        addPath(pathData = addPathNodes("M377.09 86.5C377.09 82.63 373.24 79.5 368.5 79.5C363.76 79.5 359.91 82.63 359.91 86.5"), stroke = Ink, strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }
}

/** NavProfileFilled, from the CarVolf navigation bar design (Iconsax). */
val NavProfileFilled: ImageVector by lazy {
    icon("NavProfileFilled", translationX = -348.000f, translationY = -458.500f) {
        addPath(pathData = addPathNodes("M360 470.5C362.761 470.5 365 468.261 365 465.5C365 462.739 362.761 460.5 360 460.5C357.239 460.5 355 462.739 355 465.5C355 468.261 357.239 470.5 360 470.5Z"), fill = Ink)
        addPath(pathData = addPathNodes("M360 473C354.99 473 350.91 476.36 350.91 480.5C350.91 480.78 351.13 481 351.41 481H368.59C368.87 481 369.09 480.78 369.09 480.5C369.09 476.36 365.01 473 360 473Z"), fill = Ink)
    }
}
