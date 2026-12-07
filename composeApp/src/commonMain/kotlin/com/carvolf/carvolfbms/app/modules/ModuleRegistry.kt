package com.carvolf.carvolfbms.app.modules

import com.carvolf.carvolfbms.app.modules.appointments.AppointmentsModule
import com.carvolf.carvolfbms.app.modules.billing.BillingModule
import com.carvolf.carvolfbms.app.modules.branches.BranchesModule
import com.carvolf.carvolfbms.app.modules.checkin.CheckInModule
import com.carvolf.carvolfbms.app.modules.crm.CrmModule
import com.carvolf.carvolfbms.app.modules.customers.CustomersModule
import com.carvolf.carvolfbms.app.modules.dashboard.DashboardModule
import com.carvolf.carvolfbms.app.modules.estimates.EstimatesModule
import com.carvolf.carvolfbms.app.modules.feedback.FeedbackModule
import com.carvolf.carvolfbms.app.modules.inspections.InspectionsModule
import com.carvolf.carvolfbms.app.modules.inventory.InventoryModule
import com.carvolf.carvolfbms.app.modules.leads.LeadsModule
import com.carvolf.carvolfbms.app.modules.membership.MembershipModule
import com.carvolf.carvolfbms.app.modules.notifications.NotificationsModule
import com.carvolf.carvolfbms.app.modules.staff.StaffModule
import com.carvolf.carvolfbms.app.modules.vehiclemaster.VehicleMasterModule

/** Every module in design order. Add a module here when its file exists. */
object ModuleRegistry {
    val modules: List<Module> = listOf(
        DashboardModule,
        LeadsModule,
        CustomersModule,
        AppointmentsModule,
        CheckInModule,
        InspectionsModule,
        EstimatesModule,
        InventoryModule,
        BillingModule,
        FeedbackModule,
        MembershipModule,
        CrmModule,
        StaffModule,
        BranchesModule,
        NotificationsModule,
        VehicleMasterModule,
    )

    val byId: Map<String, ScreenDef> by lazy { modules.flatMap { it.screens }.associateBy { it.id } }
}
