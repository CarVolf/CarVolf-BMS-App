package com.carvolf.carvolfbms.app.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmRadioGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmSwitch
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.shared.settings.ThemeMode
import com.carvolf.carvolfbms.shared.api.Me
import org.koin.compose.viewmodel.koinViewModel

/**
 * Profile tab: who is signed in and where, fingerprint unlock, garage and branch switching, sign-out. It also
 * opens Gate Pass ([onOpenGatePass]) and Settings ([onOpenSettings]), each null when the person's role doesn't
 * include it. [noModules] says the role opens no other section.
 * Appearance (light, dark or the phone's setting) is here too. [onExitDemo] and [onOpenAllScreens] are set only
 * in debug builds' demo mode.
 */
@Composable
fun AccountScreen(
    onOpenGatePass: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    noModules: Boolean = false,
    onExitDemo: (() -> Unit)? = null,
    onOpenAllScreens: (() -> Unit)? = null,
    viewModel: AccountViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val colors = GmTheme.colors
    GmPageColumn {
        if (onExitDemo != null) GmAlert(
            tone = Tone.Info,
            title = "Demo mode",
            message = "You're not signed in. Dashboard, Payments, Inventory and Settings show sample data; the rest need a session.",
            action = { GmButton("Exit Demo", onClick = onExitDemo, variant = ButtonVariant.Outline) },
        )
        if (noModules) GmAlert(
            "Your role doesn't include any of the app's sections. Ask your garage admin for access.",
            tone = Tone.Warning,
        )
        when (val s = state) {
            AccountState.Loading -> GmCard { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { GmSpinner() } }
            is AccountState.Failed -> GmAlert(s.message, tone = Tone.Error, action = {
                GmButton("Try Again", onClick = viewModel::load, variant = ButtonVariant.Outline, size = ButtonSize.Small)
            })
            is AccountState.Ready -> Ready(s.me, viewModel)
        }

        if (onOpenGatePass != null || onOpenSettings != null) GmCard(title = "More", contentPadding = false) {
            if (onOpenGatePass != null) GmListRow("Gate Pass", description = "Vehicles waiting to leave, GP Scanner", leading = {
                Icon(GmIcons.ScanLine, contentDescription = null, tint = colors.textMuted)
            }, showChevron = true, onClick = onOpenGatePass)
            if (onOpenGatePass != null && onOpenSettings != null) GmDivider(inset = true)
            if (onOpenSettings != null) GmListRow("Settings", description = "Company, branches, users, taxes", leading = {
                Icon(GmIcons.Settings, contentDescription = null, tint = colors.textMuted)
            }, showChevron = true, onClick = onOpenSettings)
        }

        // Outside the account state, so it works signed out (demo) and offline too.
        GmCard(title = "Appearance") {
            GmRadioGroup(
                options = ThemeMode.entries.map { GmOption(it, it.label) },
                selected = themeMode,
                onSelect = viewModel::setThemeMode,
                label = null,
            )
        }

        if (onOpenAllScreens != null) GmCard(title = "Demo", description = "Shown in debug builds only.", contentPadding = false) {
            GmListRow("All Screens", description = "Every module's sample screens", leading = {
                Icon(GmIcons.LayoutGrid, contentDescription = null, tint = colors.textMuted)
            }, showChevron = true, onClick = onOpenAllScreens)
        }

        if (state is AccountState.Ready) GmButton("Sign Out", onClick = viewModel::signOut, variant = ButtonVariant.Outline, fullWidth = true)
    }
}

@Composable
private fun Ready(me: Me, viewModel: AccountViewModel) {
    val colors = GmTheme.colors
    val name = me.staff?.name ?: me.user.name
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.section)) {
        GmCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                GmAvatar(name, size = AvatarSize.Large)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                    Text(name, style = GmType.h4, color = colors.textPrimary)
                    Text(listOfNotNull(me.staff?.roleName, me.garage?.name, me.branch?.name).joinToString(" · "), style = GmType.body, color = colors.textMuted)
                }
            }
        }

        if (me.garage == null) {
            GmAlert("This account isn't active staff of any garage. Ask the garage owner to add you.", tone = Tone.Warning)
        }

        if (viewModel.biometricAvailable) {
            val enabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()
            val message by viewModel.biometricMessage.collectAsStateWithLifecycle()
            GmCard(title = "Security") {
                Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    GmSwitch(
                        checked = enabled,
                        onCheckedChange = viewModel::setBiometric,
                        label = "Unlock with Fingerprint",
                        description = "Ask for your fingerprint or phone PIN each time the app opens. Your password isn't stored.",
                    )
                    message?.let { GmAlert(it, tone = Tone.Error) }
                }
            }
        }

        if (me.memberships.size > 1) GmCard(title = "Garage") {
            GmRadioGroup(
                options = me.memberships.map { GmOption(it.garageId, it.garageName) },
                selected = me.garage?.id,
                onSelect = viewModel::switchGarage,
                label = null,
            )
        }
        if (me.branches.size > 1) GmCard(title = "Branch") {
            GmRadioGroup(
                options = me.branches.map { GmOption(it.id, it.name) },
                selected = me.branch?.id,
                onSelect = viewModel::switchBranch,
                label = null,
            )
        }
    }
}
