package com.carvolf.carvolfbms.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.account.AccountViewModel
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmRadioGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmSwitch
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.shared.settings.ThemeMode
import org.koin.compose.viewmodel.koinViewModel

/** Functional, user-level preferences only. Garage administration remains on the web until its APIs are available. */
@Composable
fun AppSettingsScreen(onBack: () -> Unit, viewModel: AccountViewModel = koinViewModel()) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val biometricEnabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()
    val biometricMessage by viewModel.biometricMessage.collectAsStateWithLifecycle()

    GmPage(topBar = { GmTopBar("Settings", onBack = onBack) }) {
        GmPageColumn {
            GmCard(title = "Appearance") {
                Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmRadioGroup(
                        options = ThemeMode.entries.map { GmOption(it, it.label) },
                        selected = themeMode,
                        onSelect = viewModel::setThemeMode,
                        label = null,
                    )
                }
            }
            if (viewModel.biometricAvailable) GmCard(title = "Security") {
                Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    GmSwitch(
                        checked = biometricEnabled,
                        onCheckedChange = viewModel::setBiometric,
                        label = "Unlock with Fingerprint",
                        description = "Ask for your fingerprint or phone PIN each time the app opens.",
                    )
                    biometricMessage?.let { GmAlert(it, tone = Tone.Error) }
                }
            }
            GmCard(title = "About") {
                Text("CarVolf BMS", style = GmType.body, color = GmTheme.colors.textPrimary)
            }
        }
    }
}
