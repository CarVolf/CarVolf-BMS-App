package com.carvolf.carvolfbms.app.modules

import com.carvolf.carvolfbms.app.modules.checkin.CheckInModule
import com.carvolf.carvolfbms.app.modules.crm.CrmModule
import com.carvolf.carvolfbms.app.modules.dashboard.DashboardModule
import com.carvolf.carvolfbms.app.modules.estimates.EstimatesModule
import com.carvolf.carvolfbms.app.modules.leads.LeadsModule
import com.carvolf.carvolfbms.app.modules.notifications.NotificationsModule

/** Every module in design order. Add a module here when its file exists. */
object ModuleRegistry {
    val modules: List<Module> = listOf(
        DashboardModule,
        LeadsModule,
        CheckInModule,
        EstimatesModule,
        CrmModule,
        NotificationsModule,
    )

    val byId: Map<String, ScreenDef> by lazy { modules.flatMap { it.screens }.associateBy { it.id } }
}
