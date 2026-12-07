package com.carvolf.carvolfbms.ui.nav

import com.carvolf.carvolfbms.ui.screens.ai.AiModule
import com.carvolf.carvolfbms.ui.screens.appointments.AppointmentsModule
import com.carvolf.carvolfbms.ui.screens.audit.AuditModule
import com.carvolf.carvolfbms.ui.screens.auth.AuthModule
import com.carvolf.carvolfbms.ui.screens.billing.BillingModule
import com.carvolf.carvolfbms.ui.screens.branches.BranchesModule
import com.carvolf.carvolfbms.ui.screens.checkin.CheckInModule
import com.carvolf.carvolfbms.ui.screens.crm.CrmModule
import com.carvolf.carvolfbms.ui.screens.customers.CustomersModule
import com.carvolf.carvolfbms.ui.screens.dashboard.DashboardModule
import com.carvolf.carvolfbms.ui.screens.estimates.EstimatesModule
import com.carvolf.carvolfbms.ui.screens.feedback.FeedbackModule
import com.carvolf.carvolfbms.ui.screens.inspections.InspectionsModule
import com.carvolf.carvolfbms.ui.screens.inventory.InventoryModule
import com.carvolf.carvolfbms.ui.screens.leads.LeadsModule
import com.carvolf.carvolfbms.ui.screens.membership.MembershipModule
import com.carvolf.carvolfbms.ui.screens.notifications.NotificationsModule
import com.carvolf.carvolfbms.ui.screens.payments.PaymentsModule
import com.carvolf.carvolfbms.ui.screens.qc.QualityControlModule
import com.carvolf.carvolfbms.ui.screens.reports.ReportsModule
import com.carvolf.carvolfbms.ui.screens.settings.SettingsModule
import com.carvolf.carvolfbms.ui.screens.staff.StaffModule
import com.carvolf.carvolfbms.ui.screens.superadmin.SuperAdminModule
import com.carvolf.carvolfbms.ui.screens.vehiclemaster.VehicleMasterModule
import com.carvolf.carvolfbms.ui.screens.vehicles.VehiclesModule
import com.carvolf.carvolfbms.ui.screens.workorders.WorkOrdersModule
import com.carvolf.carvolfbms.ui.screens.workshop.WorkshopModule

/** Every designed staff mobile module (page "CRM Reference", sections "NN — … (Mobile)"), in design order. */
object ScreenRegistry {
    val modules: List<Module> = listOf(
        AuthModule, DashboardModule, LeadsModule, CustomersModule, VehiclesModule, AppointmentsModule,
        CheckInModule, InspectionsModule, EstimatesModule, WorkOrdersModule, WorkshopModule, QualityControlModule,
        InventoryModule, BillingModule, PaymentsModule, FeedbackModule, MembershipModule, CrmModule, StaffModule,
        BranchesModule, ReportsModule, NotificationsModule, AuditModule, SettingsModule, AiModule,
        SuperAdminModule, VehicleMasterModule,
    )

    val byId: Map<String, ScreenDef> = modules.flatMap { it.screens }.associateBy { it.id }
}
