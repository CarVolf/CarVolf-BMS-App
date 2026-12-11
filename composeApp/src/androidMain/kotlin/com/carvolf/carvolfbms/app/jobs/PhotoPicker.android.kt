package com.carvolf.carvolfbms.app.jobs

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.carvolf.carvolfbms.shared.api.PhotoUpload
import com.carvolf.carvolfbms.shared.images.FitOptions
import com.carvolf.carvolfbms.shared.images.ImageLimits
import com.carvolf.carvolfbms.shared.images.fitToBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max

private const val LONG_SIDE = ImageLimits.PHOTO_LONG_SIDE

/**
 * The camera (TakePicture, into the app's cache through its FileProvider) or the system photo picker (no storage
 * permission needed). The app declares CAMERA for the gate scanner, so the camera intent needs that permission granted.
 */
@Composable
actual fun rememberPhotoPicker(onPhoto: (PhotoUpload) -> Unit, onError: (String) -> Unit): PhotoPicker {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val photo by rememberUpdatedState(onPhoto)
    val error by rememberUpdatedState(onError)
    var preparing by remember { mutableStateOf(false) }
    // Survives the activity being recreated while the camera app is open.
    var pending by rememberSaveable { mutableStateOf<String?>(null) }

    fun prepare(uri: Uri) {
        preparing = true
        scope.launch {
            val upload = withContext(Dispatchers.IO) { runCatching { scaledJpeg(context, uri) }.getOrNull() }
            preparing = false
            if (upload != null) photo(PhotoUpload(upload)) else error("That photo couldn't be read. Try another.")
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pending?.let(Uri::parse)
        pending = null
        if (saved && uri != null) prepare(uri)
    }
    fun openCamera() {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File.createTempFile("inspection-", ".jpg", dir)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pending = uri.toString()
        camera.launch(uri)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) openCamera() else error("Allow the camera in Settings to take a photo, or choose one from the gallery.")
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) prepare(uri) }

    return object : PhotoPicker {
        override val available = true
        override val unavailableReason: String? = null
        override val preparing get() = preparing
        override fun takePhoto() {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) openCamera()
            else permission.launch(Manifest.permission.CAMERA)
        }
        override fun choosePhoto() = gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
}

/**
 * Decodes [uri] at about [LONG_SIDE] px on the long side, upright, and encodes the best-looking JPEG under
 * [ImageLimits.PHOTO_MAX_BYTES] (see [fitToBytes]).
 */
private fun scaledJpeg(context: Context, uri: Uri): ByteArray {
    val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        // ImageDecoder applies the EXIF rotation itself.
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            val longest = max(info.size.width, info.size.height)
            if (longest > LONG_SIDE) decoder.setTargetSize(info.size.width * LONG_SIDE / longest, info.size.height * LONG_SIDE / longest)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        legacyDecode(context, uri)
    }
    val sourceLongSide = max(bitmap.width, bitmap.height)
    var scaled: Bitmap? = null
    val bytes = fitToBytes(sourceLongSide, FitOptions(ImageLimits.PHOTO_MAX_BYTES)) { side, quality ->
        val frame = if (side >= sourceLongSide) bitmap else {
            scaled?.takeIf { max(it.width, it.height) == side } ?: run {
                scaled?.recycle()
                Bitmap.createScaledBitmap(bitmap, bitmap.width * side / sourceLongSide, bitmap.height * side / sourceLongSide, true).also { scaled = it }
            }
        }
        ByteArrayOutputStream().also { frame.compress(Bitmap.CompressFormat.JPEG, quality, it) }.toByteArray()
    }
    scaled?.recycle()
    bitmap.recycle()
    return bytes
}

/** Android 8 and 8.1: sample down while decoding, then scale and turn by the EXIF orientation. */
private fun legacyDecode(context: Context, uri: Uri): Bitmap {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= LONG_SIDE) sample *= 2
    val decoded = resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
        ?: error("Not an image")
    val degrees = resolver.openInputStream(uri).use { stream ->
        when (stream?.let { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }
    val longest = max(decoded.width, decoded.height)
    val scale = if (longest > LONG_SIDE) LONG_SIDE.toFloat() / longest else 1f
    if (degrees == 0f && scale == 1f) return decoded
    val matrix = Matrix().apply { postScale(scale, scale); postRotate(degrees) }
    return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
}
