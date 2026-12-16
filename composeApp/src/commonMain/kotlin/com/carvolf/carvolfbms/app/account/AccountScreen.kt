package com.carvolf.carvolfbms.app.account

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.RadioGroup
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SwitchRow
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.shared.api.Me
import org.koin.compose.viewmodel.koinViewModel

/**
 * Profile tab: who is signed in and where, plus garage and branch switching. Sign-out and personal preferences are
 * available from the shared header. Gate Pass ([onOpenGatePass]) remains role-gated; Settings ([onOpenSettings])
 * contains the functional device preferences. [onExitDemo] and [onOpenAllScreens] are set only in debug demo mode.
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
    ScreenColumn {
        if (onExitDemo != null) InlineAlert(
            tone = Tone.Info,
            title = "Demo mode",
            message = "You're not signed in. Dashboard, Payments and Inventory show sample data; garage workflows need a session.",
            action = { OutlinedButton(onClick = onExitDemo) { Text("Exit Demo") } },
        )
        if (noModules) InlineAlert(
            "Your role doesn't include any of the app's sections. Ask your garage admin for access.",
            tone = Tone.Warning,
        )
        when (val s = state) {
            AccountState.Loading -> SectionCard { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
            is AccountState.Failed -> InlineAlert(s.message, tone = Tone.Error, action = {
                OutlinedButton(onClick = viewModel::load) { Text("Try Again") }
            })
            is AccountState.Ready -> Ready(s.me, viewModel)
        }

        if (onOpenGatePass != null || onOpenSettings != null) SectionCard(title = "More", contentPadding = false) {
            if (onOpenGatePass != null) LinkRow("Gate Pass", "Vehicles waiting to leave, GP Scanner", Icons.Outlined.QrCodeScanner, onOpenGatePass)
            if (onOpenGatePass != null && onOpenSettings != null) HorizontalDivider(Modifier.padding(start = Spacing.md))
            if (onOpenSettings != null) LinkRow("Settings", "Appearance, sign-in security, app info", Icons.Outlined.Settings, onOpenSettings)
        }

        if (onOpenAllScreens != null) SectionCard(title = "Demo", description = "Shown in debug builds only.", contentPadding = false) {
            LinkRow("All Screens", "Every module's sample screens", Icons.Outlined.GridView, onOpenAllScreens)
        }

    }
}

/** A row that opens another screen: icon, title, one line of description and a chevron. */
@Composable
private fun LinkRow(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(description) },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun Ready(me: Me, viewModel: AccountViewModel) {
    val colorScheme = MaterialTheme.colorScheme
    val name = me.staff?.name ?: me.user.name
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Avatar(name, size = AvatarSize.Large)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, color = colorScheme.onSurface)
                    Text(listOfNotNull(me.staff?.roleName, me.garage?.name, me.branch?.name).joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant)
                }
            }
        }

        if (me.garage == null) {
            InlineAlert("This account isn't active staff of any garage. Ask the garage owner to add you.", tone = Tone.Warning)
        }

        if (viewModel.biometricAvailable) {
            val enabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()
            val message by viewModel.biometricMessage.collectAsStateWithLifecycle()
            SectionCard(title = "Security") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    SwitchRow(
                        checked = enabled,
                        onCheckedChange = viewModel::setBiometric,
                        label = "Unlock with Fingerprint",
                        description = "Ask for your fingerprint or phone PIN each time the app opens. Your password isn't stored.",
                    )
                    message?.let { InlineAlert(it, tone = Tone.Error) }
                }
            }
        }

        if (me.memberships.size > 1) SectionCard(title = "Garage") {
            RadioGroup(
                options = me.memberships.map { Option(it.garageId, it.garageName) },
                selected = me.garage?.id,
                onSelect = viewModel::switchGarage,
                label = null,
            )
        }
        if (me.branches.size > 1) SectionCard(title = "Branch") {
            RadioGroup(
                options = me.branches.map { Option(it.id, it.name) },
                selected = me.branch?.id,
                onSelect = viewModel::switchBranch,
                label = null,
            )
        }
    }
}
