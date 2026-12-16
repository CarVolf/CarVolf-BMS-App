package com.carvolf.carvolfbms.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.account.AccountViewModel
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.RadioGroup
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SwitchRow
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.shared.settings.ThemeMode
import org.koin.compose.viewmodel.koinViewModel

/** User preferences backed by the existing theme and biometric-lock stores. */
@Composable
fun AppSettingsScreen(onBack: () -> Unit, viewModel: AccountViewModel = koinViewModel()) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val biometricEnabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()
    val biometricMessage by viewModel.biometricMessage.collectAsStateWithLifecycle()

    AppScreen(topBar = { ScreenTopBar("Settings", onBack = onBack) }, systemBarInsets = false) {
        ScreenColumn {
            SectionCard(title = "Appearance") {
                RadioGroup(
                    options = ThemeMode.entries.map { Option(it, it.label) },
                    selected = themeMode,
                    onSelect = viewModel::setThemeMode,
                    label = null,
                )
            }
            if (viewModel.biometricAvailable) SectionCard(title = "Security") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    SwitchRow(
                        checked = biometricEnabled,
                        onCheckedChange = viewModel::setBiometric,
                        label = "Unlock with Fingerprint",
                        description = "Ask for your fingerprint or phone PIN each time the app opens.",
                    )
                    biometricMessage?.let { InlineAlert(it, tone = Tone.Error) }
                }
            }
            SectionCard(title = "About") {
                Text("CarVolf BMS", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
