package com.carvolf.carvolfbms.shared.api

import kotlinx.serialization.Serializable

/** The Staff list's status filter, as the web's. */
enum class StaffStatusFilter(val key: String) { Active("active"), Disabled("disabled") }

/** One row of GET /api/v1/staff and POST /api/v1/staff/search. [status]: active, invited or disabled. */
@Serializable
data class StaffMember(
    val id: String,
    val name: String,
    val employeeCode: String,
    val roleName: String? = null,
    val designation: String? = null,
    val department: String? = null,
    val phone: String? = null,
    /** Branch names, home branch first; null when not tied to a branch. */
    val branches: String? = null,
    val status: String,
)

@Serializable
data class StaffPage(val rows: List<StaffMember>, val total: Int, val page: Int = 1, val size: Int = 25)

@Serializable
internal data class StaffSearchBody(val q: String, val status: String? = null, val page: Int = 1, val size: Int = 25)
