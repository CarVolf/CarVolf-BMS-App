package com.carvolf.garage.app.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.garage.shared.api.Me
import org.koin.compose.viewmodel.koinViewModel

/** Account tab: who is signed in and where, garage and branch switching, sign-out. */
@Composable
fun AccountScreen(viewModel: AccountViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.padding(16.dp)) {
            when (val s = state) {
                AccountState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is AccountState.Failed -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.message, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = viewModel::load) { Text("Try Again") }
                }
                is AccountState.Ready -> Ready(s.me, viewModel)
            }
        }
    }
}

@Composable
private fun Ready(me: Me, viewModel: AccountViewModel) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(me.garage?.name ?: "No Garage", style = MaterialTheme.typography.titleLarge)
        Text(
            listOfNotNull(me.staff?.name ?: me.user.name, me.staff?.roleName, me.branch?.name).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (me.garage == null) {
            Text("This account isn't active staff of any garage. Ask the garage owner to add you.", style = MaterialTheme.typography.bodyMedium)
        }

        if (me.memberships.size > 1) {
            Section("Garage") {
                me.memberships.forEach { m ->
                    Choice(m.garageName, selected = m.garageId == me.garage?.id) { viewModel.switchGarage(m.garageId) }
                }
            }
        }
        if (me.branches.size > 1) {
            Section("Branch") {
                me.branches.forEach { b ->
                    Choice(b.name, selected = b.id == me.branch?.id) { viewModel.switchBranch(b.id) }
                }
            }
        }

        OutlinedButton(onClick = viewModel::signOut, shape = MaterialTheme.shapes.small) { Text("Sign Out") }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        content()
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = !selected, modifier = Modifier.fillMaxWidth()) {
        Text(
            if (selected) "$label (current)" else label,
            modifier = Modifier.fillMaxWidth(),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
