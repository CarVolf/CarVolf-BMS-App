package com.carvolf.carvolfbms.app

import com.carvolf.carvolfbms.app.account.AccountViewModel
import com.carvolf.carvolfbms.app.attendance.AttendanceViewModel
import com.carvolf.carvolfbms.app.create.CreateEstimateViewModel
import com.carvolf.carvolfbms.app.create.CreateInvoiceViewModel
import com.carvolf.carvolfbms.app.create.CreateJobCardViewModel
import com.carvolf.carvolfbms.app.gatepass.GatePassListViewModel
import com.carvolf.carvolfbms.app.gatepass.GateViewModel
import com.carvolf.carvolfbms.app.jobs.JobCardViewModel
import com.carvolf.carvolfbms.app.jobs.JobCardsViewModel
import com.carvolf.carvolfbms.app.services.EditServiceViewModel
import com.carvolf.carvolfbms.app.services.ServicesViewModel
import com.carvolf.carvolfbms.app.signin.BiometricLock
import com.carvolf.carvolfbms.app.signin.SignInViewModel
import com.carvolf.carvolfbms.app.signin.NoBiometricLock
import com.carvolf.carvolfbms.shared.settings.InMemoryThemeStore
import com.carvolf.carvolfbms.shared.settings.ThemeStore
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.GarageService
import com.carvolf.carvolfbms.shared.api.VehicleDetail
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.auth.SessionStore
import com.carvolf.carvolfbms.app.modules.dashboard.OverviewViewModel
import com.carvolf.carvolfbms.app.modules.inventory.PartsViewModel
import com.carvolf.carvolfbms.app.staff.StaffViewModel
import com.carvolf.carvolfbms.app.vehicles.AddVehicleViewModel
import com.carvolf.carvolfbms.app.vehicles.EditVehicleViewModel
import com.carvolf.carvolfbms.app.vehicles.VehicleViewModel
import com.carvolf.carvolfbms.app.vehicles.VehiclesViewModel
import com.carvolf.carvolfbms.app.modules.payments.PaymentsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Build facts the screens need. [developerTools] is true only in debug builds: it allows the sample-data demo. [version] is the
 * platform's version name, shown in Settings → About; blank when the platform doesn't give one.
 */
data class AppEnvironment(val developerTools: Boolean = false, val version: String = "")

/** Everything the screens need. The platform supplies [ApiConfig], [SessionStore], [AppEnvironment] and [ThemeStore]. */
fun appModule(
    config: ApiConfig,
    session: SessionStore,
    environment: AppEnvironment = AppEnvironment(),
    biometricLock: BiometricLock = NoBiometricLock,
    themeStore: ThemeStore = InMemoryThemeStore(),
) = module {
    single { config }
    single { session }
    single { environment }
    single { biometricLock }
    single { themeStore }
    single { ApiClient(get(), get()) }
    single { AuthRepository(get(), get()) }
    viewModelOf(::SignInViewModel)
    viewModelOf(::AccountViewModel)
    viewModelOf(::JobCardsViewModel)
    viewModel { (id: String) -> JobCardViewModel(id, get()) }
    viewModelOf(::CreateJobCardViewModel)
    viewModelOf(::CreateEstimateViewModel)
    viewModelOf(::CreateInvoiceViewModel)
    viewModelOf(::GatePassListViewModel)
    viewModelOf(::OverviewViewModel)
    viewModelOf(::PaymentsViewModel)
    viewModelOf(::PartsViewModel)
    viewModelOf(::VehiclesViewModel)
    viewModel { (id: String) -> VehicleViewModel(id, get()) }
    viewModelOf(::AddVehicleViewModel)
    viewModel { (vehicle: VehicleDetail) -> EditVehicleViewModel(vehicle, get()) }
    viewModelOf(::ServicesViewModel)
    viewModelOf(::StaffViewModel)
    viewModelOf(::AttendanceViewModel)
    viewModel { params -> EditServiceViewModel(params.getOrNull<GarageService>(), get()) }
    viewModel { (number: String) -> GateViewModel(get(), number.ifBlank { null }) }
}
