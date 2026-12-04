package com.carvolf.garage.app

import com.carvolf.garage.app.account.AccountViewModel
import com.carvolf.garage.app.jobs.JobCardViewModel
import com.carvolf.garage.app.jobs.JobCardsViewModel
import com.carvolf.garage.app.signin.SignInViewModel
import com.carvolf.garage.shared.api.ApiClient
import com.carvolf.garage.shared.api.ApiConfig
import com.carvolf.garage.shared.auth.AuthRepository
import com.carvolf.garage.shared.auth.SessionStore
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Everything the screens need. The platform supplies [ApiConfig] and [SessionStore]. */
fun appModule(config: ApiConfig, session: SessionStore) = module {
    single { config }
    single { session }
    single { ApiClient(get(), get()) }
    single { AuthRepository(get(), get()) }
    viewModelOf(::SignInViewModel)
    viewModelOf(::AccountViewModel)
    viewModelOf(::JobCardsViewModel)
    viewModel { (id: String) -> JobCardViewModel(id, get()) }
}
