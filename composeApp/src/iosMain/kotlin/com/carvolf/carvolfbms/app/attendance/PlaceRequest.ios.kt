package com.carvolf.carvolfbms.app.attendance

import androidx.compose.runtime.Composable

/** Location (CoreLocation) comes with the iOS release; until then check in on the website where the garage asks for it. */
@Composable
actual fun rememberPlaceRequest(onResult: (PlaceResult) -> Unit): () -> Unit =
    { onResult(PlaceResult.Failed("Sharing your location isn't available on iPhone yet. Check in from My Attendance on the website.")) }
