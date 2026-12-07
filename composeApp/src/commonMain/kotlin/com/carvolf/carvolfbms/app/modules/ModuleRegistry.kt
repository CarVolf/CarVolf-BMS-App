package com.carvolf.carvolfbms.app.modules

import com.carvolf.carvolfbms.app.modules.leads.LeadsModule

/** Every module in design order. Add a module here when its file exists. */
object ModuleRegistry {
    val modules: List<Module> = listOf(
        LeadsModule,
    )

    val byId: Map<String, ScreenDef> by lazy { modules.flatMap { it.screens }.associateBy { it.id } }
}
