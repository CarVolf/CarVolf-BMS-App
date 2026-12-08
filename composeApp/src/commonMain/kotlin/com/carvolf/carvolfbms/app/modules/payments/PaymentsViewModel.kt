package com.carvolf.carvolfbms.app.modules.payments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.followBranch
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.api.AgeBucket
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.OutstandingPage
import com.carvolf.carvolfbms.shared.api.PaymentsOverview
import com.carvolf.carvolfbms.shared.api.PaymentsPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Payments tab (15.1, 15.2) when signed in: GET /api/v1/payments and /payments/outstanding at the chosen branch. */
class PaymentsViewModel(private val api: ApiClient, auth: AuthRepository) : ViewModel() {
    private val _period = MutableStateFlow(PaymentsPeriod.Month)
    val period: StateFlow<PaymentsPeriod> = _period
    private val _age = MutableStateFlow<AgeBucket?>(null)
    val age: StateFlow<AgeBucket?> = _age
    private val paymentsLoader = Loader<PaymentsOverview>(viewModelScope)
    private val outstandingLoader = Loader<OutstandingPage>(viewModelScope)
    val payments = paymentsLoader.state
    val outstanding = outstandingLoader.state

    init {
        viewModelScope.followBranch(auth) { first ->
            loadPayments(clear = !first)
            loadOutstanding(clear = !first)
        }
    }

    fun selectPeriod(period: PaymentsPeriod) {
        if (period == _period.value) return
        _period.value = period
        loadPayments()
    }

    fun selectAge(age: AgeBucket?) {
        if (age == _age.value) return
        _age.value = age
        loadOutstanding(clear = true)
    }

    fun refreshPayments() = loadPayments(refreshing = true)

    fun refreshOutstanding() = loadOutstanding(refreshing = true)

    private fun loadPayments(refreshing: Boolean = false, clear: Boolean = false) {
        val period = _period.value
        paymentsLoader.load(refreshing, clear) { api.payments(period) }
    }

    private fun loadOutstanding(refreshing: Boolean = false, clear: Boolean = false) {
        val age = _age.value
        outstandingLoader.load(refreshing, clear) { api.outstanding(age) }
    }
}
