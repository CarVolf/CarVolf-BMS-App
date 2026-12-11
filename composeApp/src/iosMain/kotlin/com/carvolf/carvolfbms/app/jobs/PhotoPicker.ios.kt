package com.carvolf.carvolfbms.app.jobs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.carvolf.carvolfbms.shared.api.PhotoUpload

/** iPhone photos (PHPicker and the camera) come with the iOS release; until then points are added without one. */
@Composable
actual fun rememberPhotoPicker(onPhoto: (PhotoUpload) -> Unit, onError: (String) -> Unit): PhotoPicker = remember {
    object : PhotoPicker {
        override val available = false
        override val unavailableReason = "Adding a photo isn't available on iPhone yet. Add the point now and the photo on the web."
        override val preparing = false
        override fun takePhoto() = Unit
        override fun choosePhoto() = Unit
    }
}
