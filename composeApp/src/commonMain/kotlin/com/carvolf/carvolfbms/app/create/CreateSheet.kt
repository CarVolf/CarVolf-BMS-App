package com.carvolf.carvolfbms.app.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner

/**
 * Gives a create sheet view models of its own: made when the sheet opens, kept across rotation, cleared when it
 * closes. Without it they'd belong to the screen underneath, and the next New would open on the last form.
 */
@Composable
internal fun CreateSheetScope(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalViewModelStoreOwner provides rememberViewModelStoreOwner(), content = content)
}
