package com.carvolf.carvolfbms.app.modules

import com.carvolf.carvolfbms.app.modules.appointments.AppointmentsModule
import com.carvolf.carvolfbms.app.modules.billing.BillingModule
import com.carvolf.carvolfbms.app.modules.branches.BranchesModule
import com.carvolf.carvolfbms.app.modules.checkin.CheckInModule
import com.carvolf.carvolfbms.app.modules.crm.CrmModule
import com.carvolf.carvolfbms.app.modules.dashboard.DashboardModule
import com.carvolf.carvolfbms.app.modules.estimates.EstimatesModule
import com.carvolf.carvolfbms.app.modules.inspections.InspectionsModule
import com.carvolf.carvolfbms.app.modules.leads.LeadsModule
import com.carvolf.carvolfbms.app.modules.notifications.NotificationsModule
import com.carvolf.carvolfbms.app.modules.staff.StaffModule

/** Every module in design order. Add a module here when its file exists. */
object ModuleRegistry {
    val modules: List<Module> = listOf(
        DashboardModule,
        LeadsModule,
        AppointmentsModule,
        CheckInModule,
        InspectionsModule,
        EstimatesModule,
        BillingModule,
        CrmModule,
        StaffModule,
        BranchesModule,
        NotificationsModule,
    )

    val byId: Map<String, ScreenDef> by lazy { modules.flatMap { it.screens }.associateBy { it.id } }
}
