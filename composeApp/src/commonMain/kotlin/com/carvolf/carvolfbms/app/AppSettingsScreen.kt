package com.carvolf.carvolfbms.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.account.AccountViewModel
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmRadioGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmSwitch
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.TabStyle
import com.carvolf.carvolfbms.shared.settings.ThemeMode
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * This phone's preferences, backed by the existing theme and biometric-lock stores, and the garage's settings:
 * [onOpenServices] is null for people who can't see the garage's services.
 */
@Composable
fun AppSettingsScreen(onBack: () -> Unit, onOpenServices: (() -> Unit)? = null, viewModel: AccountViewModel = koinViewModel()) {
    val environment = koinInject<AppEnvironment>()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val biometricEnabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()
    val biometricMessage by viewModel.biometricMessage.collectAsStateWithLifecycle()

    GmPage(topBar = { GmTopBar("Settings", onBack = onBack, showTitle = true) }, systemBarInsets = false) {
        GmPageColumn {
            if (onOpenServices != null) GmCard(title = "Garage", contentPadding = false) {
                GmListRow("Services", description = "Prices, time, GST and parts", leading = {
                    Icon(GmIcons.Wrench, contentDescription = null, tint = GmTheme.colors.textMuted)
                }, showChevron = true, onClick = onOpenServices)
            }
            GmCard(title = "Appearance", description = "Theme for this phone. It stays as you set it, whatever the phone's own setting.") {
                GmTabs(
                    tabs = ThemeMode.entries.map { GmTab(it.label) },
                    selectedIndex = ThemeMode.entries.indexOf(themeMode),
                    onSelect = { viewModel.setThemeMode(ThemeMode.entries[it]) },
                    style = TabStyle.Segmented,
                )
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
                Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    GmKeyValue("App", "CarVolf BMS")
                    if (environment.version.isNotBlank()) GmKeyValue("Version", environment.version)
                }
            }
        }
    }
}
