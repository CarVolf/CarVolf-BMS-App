package com.carvolf.carvolfbms.app.jobs

import androidx.compose.runtime.Composable
import com.carvolf.carvolfbms.shared.api.PhotoUpload

/**
 * Takes or chooses a photo for an inspection point and hands it over scaled down: JPEG, upright, at most 1600 px
 * on the long side and under 256 KB (ImageLimits.PHOTO_MAX_BYTES), at the best quality that fits. [available] is false where the platform can't yet ([unavailableReason] says so).
 */
interface PhotoPicker {
    val available: Boolean
    val unavailableReason: String?
    /** Busy turning the picked photo into an upload. */
    val preparing: Boolean
    fun takePhoto()
    fun choosePhoto()
}

/** [onPhoto] gets the scaled photo; [onError] a reason to show when it couldn't be read or the camera was refused. */
@Composable
expect fun rememberPhotoPicker(onPhoto: (PhotoUpload) -> Unit, onError: (String) -> Unit): PhotoPicker
