package com.carvolf.carvolfgarage.app.account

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
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.components.AvatarSize
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonVariant
import com.carvolf.carvolfgarage.app.designsystem.components.CvAlert
import com.carvolf.carvolfgarage.app.designsystem.components.CvAvatar
import com.carvolf.carvolfgarage.app.designsystem.components.CvButton
import com.carvolf.carvolfgarage.app.designsystem.components.CvCard
import com.carvolf.carvolfgarage.app.designsystem.components.CvListRow
import com.carvolf.carvolfgarage.app.designsystem.components.CvSpinner
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonSize
import com.carvolf.carvolfgarage.app.designsystem.components.CvOption
import com.carvolf.carvolfgarage.app.designsystem.components.CvPageColumn
import com.carvolf.carvolfgarage.app.designsystem.components.CvRadioGroup
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import com.carvolf.carvolfgarage.app.designsystem.tokens.Tone
import com.carvolf.carvolfgarage.shared.api.Me
import org.koin.compose.viewmodel.koinViewModel

/**
 * Account tab: who is signed in and where, garage and branch switching, sign-out.
 * [onOpenDesignSystem] is set only in debug builds.
 */
@Composable
fun AccountScreen(onOpenDesignSystem: (() -> Unit)? = null, viewModel: AccountViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = CvTheme.colors
    CvPageColumn {
        when (val s = state) {
            AccountState.Loading -> CvCard { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CvSpinner() } }
            is AccountState.Failed -> CvAlert(s.message, tone = Tone.Error, action = {
                CvButton("Try Again", onClick = viewModel::load, variant = ButtonVariant.Outline, size = ButtonSize.Small)
            })
            is AccountState.Ready -> Ready(s.me, viewModel)
        }

        // Outside the account state so the showcase opens offline too.
        if (onOpenDesignSystem != null) CvCard(title = "Developer", description = "Shown in debug builds only.", contentPadding = false) {
            CvListRow("Design System", description = "Tokens and every component", leading = {
                Icon(CvIcons.Palette, contentDescription = null, tint = colors.textMuted)
            }, showChevron = true, onClick = onOpenDesignSystem)
        }

        if (state is AccountState.Ready) CvButton("Sign Out", onClick = viewModel::signOut, variant = ButtonVariant.Outline, fullWidth = true)
    }
}

@Composable
private fun Ready(me: Me, viewModel: AccountViewModel) {
    val colors = CvTheme.colors
    val name = me.staff?.name ?: me.user.name
    Column(verticalArrangement = Arrangement.spacedBy(CvSpacing.section)) {
        CvCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CvSpacing.md)) {
                CvAvatar(name, size = AvatarSize.Large)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(CvSpacing.xxs)) {
                    Text(name, style = CvType.h4, color = colors.textPrimary)
                    Text(listOfNotNull(me.staff?.roleName, me.garage?.name, me.branch?.name).joinToString(" · "), style = CvType.body, color = colors.textMuted)
                }
            }
        }

        if (me.garage == null) {
            CvAlert("This account isn't active staff of any garage. Ask the garage owner to add you.", tone = Tone.Warning)
        }

        if (me.memberships.size > 1) CvCard(title = "Garage") {
            CvRadioGroup(
                options = me.memberships.map { CvOption(it.garageId, it.garageName) },
                selected = me.garage?.id,
                onSelect = viewModel::switchGarage,
                label = null,
            )
        }
        if (me.branches.size > 1) CvCard(title = "Branch") {
            CvRadioGroup(
                options = me.branches.map { CvOption(it.id, it.name) },
                selected = me.branch?.id,
                onSelect = viewModel::switchBranch,
                label = null,
            )
        }
    }
}
