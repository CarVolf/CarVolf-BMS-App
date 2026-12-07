package com.carvolf.carvolfbms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carvolf.carvolfbms.api.ApiClient
import com.carvolf.carvolfbms.api.ApiConfig
import com.carvolf.carvolfbms.auth.AuthRepository
import com.carvolf.carvolfbms.auth.SessionStore
import com.carvolf.carvolfbms.ui.CarVolfTheme
import com.carvolf.carvolfbms.ui.home.HomeState
import com.carvolf.carvolfbms.ui.home.HomeViewModel
import com.carvolf.carvolfbms.ui.nav.AppShell
import com.carvolf.carvolfbms.ui.nav.SessionInfo
import com.carvolf.carvolfbms.ui.signin.SignInScreen

/** The app's long-lived objects. The platform supplies [ApiConfig] and a secure [SessionStore]. */
class AppGraph(config: ApiConfig, session: SessionStore) {
    val auth = AuthRepository(ApiClient(config, session), session)
}

private val DemoSession = SessionInfo("Sufiyan", "CarVolf Garage", "Mumbai Workshop", "Admin")

/**
 * Root: sign-in until a session exists, then the app shell. A 401 anywhere returns here.
 * [demoAvailable] (debug builds only) adds a way to browse the designed screens with sample data
 * and no session; nothing in demo mode talks to the server. [demoScreen] opens the demo on that screen id.
 */
@Composable
fun App(graph: AppGraph, demoAvailable: Boolean = false, demoScreen: String? = null) {
    CarVolfTheme {
        val signedIn by graph.auth.signedIn.collectAsStateWithLifecycle()
        var demo by rememberSaveable { mutableStateOf(demoAvailable && demoScreen != null) }
        when {
            signedIn -> {
                val home: HomeViewModel = viewModel { HomeViewModel(graph.auth) }
                val state by home.state.collectAsStateWithLifecycle()
                when (val st = state) {
                    HomeState.Loading -> AccountGate(null, home)
                    is HomeState.Failed -> AccountGate(st.message, home)
                    is HomeState.Ready -> {
                        val me = st.me
                        // e.g. removed from every garage: let the person leave this account.
                        if (me.garage == null) AccountGate("This account isn't active staff of any garage. Ask the garage owner to add you.", home)
                        else AppShell(
                            graph.auth,
                            SessionInfo(
                                name = me.staff?.name ?: me.user.name,
                                garage = me.garage.name,
                                branch = me.branch?.name ?: "",
                                role = me.staff?.roleName ?: "Staff",
                            ),
                            onExitDemo = null,
                        )
                    }
                }
            }
            demo && demoAvailable -> AppShell(null, DemoSession, onExitDemo = { demo = false }, startScreen = demoScreen)
            else -> SignInScreen(graph.auth, onDemo = if (demoAvailable) ({ demo = true }) else null)
        }
    }
}

/** Shown while /me loads ([message] null) or when the account can't open the app yet. */
@Composable
private fun AccountGate(message: String?, home: HomeViewModel) {
    val c = Cv.colors
    Column(
        Modifier.fillMaxSize().background(c.background).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (message == null) CircularProgressIndicator(color = c.primary)
        else {
            Body(message)
            PrimaryButton("Try Again") { home.load() }
            SecondaryButton("Sign Out", textColor = c.red) { home.signOut() }
        }
    }
}
