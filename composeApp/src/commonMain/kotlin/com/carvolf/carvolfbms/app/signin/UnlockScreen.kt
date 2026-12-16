package com.carvolf.carvolfbms.app.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import kotlinx.coroutines.launch

/**
 * Shown instead of the app while a fingerprint-locked session waits. It asks for the fingerprint as soon as it
 * opens; the buttons are only for after the person closes the prompt. "Use Password Instead" forgets the
 * session on this phone and goes to sign-in.
 */
@Composable
fun UnlockScreen(lock: BiometricLock, onUsePassword: () -> Unit) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun unlock() {
        if (busy) return
        busy = true
        error = null
        scope.launch {
            when (val result = lock.unlock()) {
                UnlockResult.Unlocked, UnlockResult.Cancelled -> Unit
                is UnlockResult.Failed -> error = result.message
                // The sealed session is gone; App() shows sign-in on its own. Nothing to show here.
                is UnlockResult.SignInAgain -> Unit
            }
            busy = false
        }
    }

    LaunchedEffect(Unit) { unlock() }

    AppScreen {
        Box(Modifier.fillMaxSize().padding(it).padding(Spacing.screen), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = Widths.form).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                IconTile(Icons.Outlined.Lock, size = 48.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(
                        "CarVolf BMS is Locked",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "Use your fingerprint or phone PIN to open it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
                error?.let { InlineAlert(it, tone = Tone.Error) }
                Button(onClick = ::unlock, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    if (busy) {
                        CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp, color = LocalContentColor.current)
                    } else {
                        Text("Unlock")
                    }
                }
                TextButton(onClick = onUsePassword, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Use Password Instead") }
            }
        }
    }
}
