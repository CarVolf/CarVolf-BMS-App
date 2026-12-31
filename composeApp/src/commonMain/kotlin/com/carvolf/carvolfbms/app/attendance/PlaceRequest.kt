package com.carvolf.carvolfbms.app.attendance

import androidx.compose.runtime.Composable
import com.carvolf.carvolfbms.shared.api.Place

/** The phone's location for a check-in, or why there isn't one, in words to show. */
sealed interface PlaceResult {
    data class Found(val place: Place) : PlaceResult
    data class Failed(val message: String) : PlaceResult
}

/**
 * Returns a function that reads the phone's location once and gives it to [onResult]. It asks for the permission
 * itself, only when called: garages that don't check the location never see the question.
 */
@Composable
expect fun rememberPlaceRequest(onResult: (PlaceResult) -> Unit): () -> Unit
