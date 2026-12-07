package com.carvolf.carvolfbms.app.modules

import com.carvolf.carvolfbms.app.modules.ai.AiModule
import com.carvolf.carvolfbms.app.modules.appointments.AppointmentsModule
import com.carvolf.carvolfbms.app.modules.audit.AuditModule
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
import com.carvolf.carvolfbms.app.modules.payments.PaymentsModule
import com.carvolf.carvolfbms.app.modules.qc.QualityControlModule
import com.carvolf.carvolfbms.app.modules.reports.ReportsModule
import com.carvolf.carvolfbms.app.modules.settings.SettingsModule
import com.carvolf.carvolfbms.app.modules.staff.StaffModule
import com.carvolf.carvolfbms.app.modules.superadmin.SuperAdminModule
import com.carvolf.carvolfbms.app.modules.vehiclemaster.VehicleMasterModule
import com.carvolf.carvolfbms.app.modules.vehicles.VehiclesModule
import com.carvolf.carvolfbms.app.modules.workorders.WorkOrdersModule
import com.carvolf.carvolfbms.app.modules.workshop.WorkshopModule

/** Every module in design order. Add a module here when its file exists. */
object ModuleRegistry {
    val modules: List<Module> = listOf(
        DashboardModule,
        LeadsModule,
        CustomersModule,
        VehiclesModule,
        AppointmentsModule,
        CheckInModule,
        InspectionsModule,
        EstimatesModule,
        WorkOrdersModule,
        WorkshopModule,
        QualityControlModule,
        InventoryModule,
        BillingModule,
        PaymentsModule,
        FeedbackModule,
        MembershipModule,
        CrmModule,
        StaffModule,
        BranchesModule,
        ReportsModule,
        NotificationsModule,
        AuditModule,
        SettingsModule,
        AiModule,
        SuperAdminModule,
        VehicleMasterModule,
    )

    val byId: Map<String, ScreenDef> by lazy { modules.flatMap { it.screens }.associateBy { it.id } }
}
