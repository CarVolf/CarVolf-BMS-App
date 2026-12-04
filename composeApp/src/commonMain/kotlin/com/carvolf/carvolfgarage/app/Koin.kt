package com.carvolf.carvolfgarage.app

import com.carvolf.carvolfgarage.app.account.AccountViewModel
import com.carvolf.carvolfgarage.app.jobs.JobCardViewModel
import com.carvolf.carvolfgarage.app.jobs.JobCardsViewModel
import com.carvolf.carvolfgarage.app.signin.BiometricLogin
import com.carvolf.carvolfgarage.app.signin.SignInViewModel
import com.carvolf.carvolfgarage.app.signin.UnavailableBiometricLogin
import com.carvolf.carvolfgarage.shared.api.ApiClient
import com.carvolf.carvolfgarage.shared.api.ApiConfig
import com.carvolf.carvolfgarage.shared.auth.AuthRepository
import com.carvolf.carvolfgarage.shared.auth.SessionStore
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Build facts the screens need. [developerTools] is true only in debug builds: it shows the Design System screen. */
data class AppEnvironment(val developerTools: Boolean = false)

/** Everything the screens need. The platform supplies [ApiConfig], [SessionStore] and [AppEnvironment]. */
fun appModule(
    config: ApiConfig,
    session: SessionStore,
    environment: AppEnvironment = AppEnvironment(),
    biometricLogin: BiometricLogin = UnavailableBiometricLogin,
) = module {
    single { config }
    single { session }
    single { environment }
    single { biometricLogin }
    single { ApiClient(get(), get()) }
    single { AuthRepository(get(), get()) }
    viewModelOf(::SignInViewModel)
    viewModelOf(::AccountViewModel)
    viewModelOf(::JobCardsViewModel)
    viewModel { (id: String) -> JobCardViewModel(id, get()) }
}
