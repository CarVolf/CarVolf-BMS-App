package com.carvolf.carvolfbms.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carvolf.carvolfbms.auth.AuthRepository
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.GroupLabel
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.ListRow
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.home.HomeState
import com.carvolf.carvolfbms.ui.home.HomeViewModel
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.LocalSession
import com.carvolf.carvolfbms.ui.nav.ScreenRegistry

/** "Modules" tab: every designed module, each expandable to its screens. */
@Composable
fun ModulesMenuScreen() {
    val nav = LocalNav.current
    var open by rememberSaveable { mutableStateOf("") }
    CvScreen("All Modules", subtitle = "${ScreenRegistry.modules.size} modules", back = false) {
        ScreenRegistry.modules.forEach { m ->
            CvCard(padding = 12.dp, spacing = 8.dp) {
                ListRow(m.title, "${m.screens.size} screens", m.icon, Tone.Blue, onClick = { open = if (open == m.number) "" else m.number })
                if (open == m.number) {
                    HairLine()
                    m.screens.forEach { s ->
                        ListRow("${s.id}  ${s.title}", onClick = { nav.open(s.id) })
                    }
                }
            }
        }
    }
}

/** "Profile" tab: who is signed in, garage/branch switching (live API), settings shortcuts, sign-out. */
@Composable
fun ProfileScreen(auth: AuthRepository?, onExitDemo: (() -> Unit)?) {
    val nav = LocalNav.current
    val s = LocalSession.current
    CvScreen("Profile", back = false) {
        CvCard(radius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Avatar(initialsOf(s.name), 56.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(s.name, style = MaterialTheme.typography.titleLarge, color = Cv.colors.text)
                    Caption("${s.role} • ${s.branch}")
                }
                if (auth == null) NanoChip("Demo", Tone.Orange)
            }
        }
        if (auth != null) AccountSwitcher(auth)
        GroupLabel("SETTINGS")
        CvCard(padding = 12.dp, spacing = 4.dp) {
            ListRow("Company Profile", null, Icons.Outlined.Business, onClick = { nav.open("24.1") })
            ListRow("Branch Management", null, Icons.Outlined.Store, onClick = { nav.open("24.2") })
            ListRow("System Preferences", null, Icons.Outlined.Settings, onClick = { nav.open("24.9") })
        }
        if (auth != null) {
            val vm: HomeViewModel = viewModel { HomeViewModel(auth) }
            SecondaryButton("Sign Out", icon = Icons.AutoMirrored.Outlined.Logout, textColor = Cv.colors.red) { vm.signOut() }
        } else if (onExitDemo != null) {
            Caption("Demo mode shows sample data only (debug builds).")
            SecondaryButton("Exit Demo", icon = Icons.AutoMirrored.Outlined.Logout, textColor = Cv.colors.red, onClick = onExitDemo)
        }
    }
}

@Composable
private fun AccountSwitcher(auth: AuthRepository) {
    val vm: HomeViewModel = viewModel { HomeViewModel(auth) }
    val state by vm.state.collectAsStateWithLifecycle()
    when (val st = state) {
        HomeState.Loading -> CircularProgressIndicator(Modifier.padding(8.dp))
        is HomeState.Failed -> CvCard { Body(st.message); SecondaryButton("Try Again", height = 44.dp) { vm.load() } }
        is HomeState.Ready -> {
            val me = st.me
            if (me.garage == null) CvCard { Body("This account isn't active staff of any garage. Ask the garage owner to add you.") }
            if (me.memberships.size > 1) {
                GroupLabel("GARAGE")
                CvCard(padding = 12.dp, spacing = 4.dp) {
                    me.memberships.forEach { m ->
                        val current = m.garageId == me.garage?.id
                        ListRow(m.garageName, if (current) "Current" else null, onClick = if (current) null else ({ vm.switchGarage(m.garageId) }))
                    }
                }
            }
            if (me.branches.size > 1) {
                GroupLabel("BRANCH")
                CvCard(padding = 12.dp, spacing = 4.dp) {
                    me.branches.forEach { b ->
                        val current = b.id == me.branch?.id
                        ListRow(b.name, if (current) "Current" else null, onClick = if (current) null else ({ vm.switchBranch(b.id) }))
                    }
                }
            }
        }
    }
}
