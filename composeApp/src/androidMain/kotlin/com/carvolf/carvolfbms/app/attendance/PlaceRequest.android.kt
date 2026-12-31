package com.carvolf.carvolfbms.app.attendance

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.carvolf.carvolfbms.shared.api.Place
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Precise and approximate together: Android 12 ignores a request for precise alone. */
private val PERMISSIONS = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

/** Good enough to use at once; the smallest distance a garage can ask for is 50 m. */
private const val GOOD_METRES = 50f
private const val WAIT_MS = 15_000L

@Composable
actual fun rememberPlaceRequest(onResult: (PlaceResult) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val report by rememberUpdatedState(onResult)
    val read: () -> Unit = { scope.launch { report(readPlace(context)) } }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { answers ->
        when {
            answers[Manifest.permission.ACCESS_FINE_LOCATION] == true -> read()
            // An approximate location is off by a kilometre or more, so the garage would refuse it.
            answers[Manifest.permission.ACCESS_COARSE_LOCATION] == true ->
                report(PlaceResult.Failed("Your garage checks that you're there, which needs your precise location. Turn on Precise for CarVolf BMS in the phone's settings."))
            else -> report(PlaceResult.Failed("Location is off for CarVolf BMS. Allow it in the phone's settings, then try again."))
        }
    }
    return {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) read()
        else ask.launch(PERMISSIONS)
    }
}

/** Asks every location source at once: the first good fix wins, else the best one that came within [WAIT_MS]. */
@SuppressLint("MissingPermission") // Called only with precise location granted.
private suspend fun readPlace(context: Context): PlaceResult {
    val manager = context.getSystemService(LocationManager::class.java)
    if (manager == null || !LocationManagerCompat.isLocationEnabled(manager)) return PlaceResult.Failed("Turn on the phone's location, then try again.")
    val sources = manager.getProviders(true) - LocationManager.PASSIVE_PROVIDER
    val fixes = Channel<Location?>(Channel.UNLIMITED)
    val cancel = CancellationSignal()
    var best: Location? = null
    try {
        val main = ContextCompat.getMainExecutor(context)
        sources.forEach { source -> LocationManagerCompat.getCurrentLocation(manager, source, cancel, main) { fixes.trySend(it) } }
        withTimeoutOrNull(WAIT_MS) {
            repeat(sources.size) {
                val fix = fixes.receive() ?: return@repeat
                if (fix.accuracy < (best?.accuracy ?: Float.MAX_VALUE)) best = fix
                if (fix.accuracy <= GOOD_METRES) return@withTimeoutOrNull
            }
        }
    } catch (e: SecurityException) {
        return PlaceResult.Failed("Location is off for CarVolf BMS. Allow it in the phone's settings, then try again.")
    } finally {
        cancel.cancel()
    }
    return best?.let { PlaceResult.Found(Place(it.latitude, it.longitude)) }
        ?: PlaceResult.Failed("Couldn't get your location. Try again outdoors or near a window.")
}
